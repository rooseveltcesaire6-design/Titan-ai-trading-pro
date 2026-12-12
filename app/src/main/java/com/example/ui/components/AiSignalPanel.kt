package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ai.AiInsightResponse
import com.example.domain.model.ConfidenceTier
import com.example.domain.model.MarketAvailability
import com.example.domain.model.SignalDirection
import com.example.domain.model.SignalDuration
import com.example.domain.model.TradingSignal
import com.example.i18n.LocalizedStrings
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.SignalCallGreen
import com.example.ui.theme.SignalCallGreenDim
import com.example.ui.theme.SignalPutRed
import com.example.ui.theme.SignalPutRedDim
import com.example.ui.theme.SignalWaitYellow
import com.example.ui.theme.SignalWaitYellowDim
import com.example.ui.theme.SubtleBorderBlue
import com.example.ui.theme.TerminalSurface
import com.example.ui.theme.TerminalSurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AiSignalPanel(
    signal: TradingSignal?,
    aiInsight: AiInsightResponse?,
    nowMs: Long,
    priceDecimals: Int,
    strings: LocalizedStrings,
    onRecordSignal: () -> Unit,
    modifier: Modifier = Modifier
) {
    val direction = signal?.direction ?: SignalDirection.WAIT
    val accentColor by animateColorAsState(
        targetValue = when (direction) {
            SignalDirection.CALL -> SignalCallGreen
            SignalDirection.PUT -> SignalPutRed
            SignalDirection.WAIT -> SignalWaitYellow
        },
        animationSpec = tween(300),
        label = "signalAccent"
    )
    val dimBg = when (direction) {
        SignalDirection.CALL -> SignalCallGreenDim
        SignalDirection.PUT -> SignalPutRedDim
        SignalDirection.WAIT -> SignalWaitYellowDim
    }

    val directionText = when (direction) {
        SignalDirection.CALL -> strings.signalCallBuy
        SignalDirection.PUT -> strings.signalPutSell
        SignalDirection.WAIT -> strings.signalWait
    }

    val tierLabel = when (signal?.confidenceTier ?: ConfidenceTier.WAIT) {
        ConfidenceTier.WAIT -> strings.confWait
        ConfidenceTier.WEAK -> strings.confWeak
        ConfidenceTier.MODERATE -> strings.confModerate
        ConfidenceTier.STRONG -> strings.confStrong
        ConfidenceTier.VERY_STRONG -> strings.confVeryStrong
    }

    val timeFormatter = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
    val signalTimeText = signal?.let { timeFormatter.format(Date(it.generatedAtMs)) } ?: "--:--:--"
    val remainingSec = signal?.let { ((it.expiresAtMs - nowMs) / 1000L).coerceAtLeast(0L) } ?: 0L
    val countdownText = "%02d:%02d".format(remainingSec / 60, remainingSec % 60)

    Column(
        modifier = modifier
            .shadow(12.dp, RoundedCornerShape(18.dp), ambientColor = accentColor, spotColor = accentColor)
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(TerminalSurfaceElevated, TerminalSurface, ObsidianNight)
                )
            )
            .border(1.5.dp, accentColor.copy(alpha = 0.75f), RoundedCornerShape(18.dp))
            .padding(14.dp)
            .testTag("ai_signal_panel")
    ) {
        // AI Header with Neural Core emblem & Active Status Badge
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = R.drawable.img_titan_ai_core),
                    contentDescription = "Titan AI Core",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .border(1.dp, NeonCyan, CircleShape)
                )
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        text = "AI SIGNAL ENGINE",
                        style = MaterialTheme.typography.labelLarge,
                        color = NeonCyan
                    )
                    Text(
                        text = "${strings.labelStatus}: ${
                            when {
                                signal?.availability == MarketAvailability.OTC_FEED_UNAVAILABLE ||
                                    signal?.availability == MarketAvailability.INSUFFICIENT_DATA ||
                                    signal?.availability == MarketAvailability.ERROR -> strings.statusInsufficient
                                signal?.isActive == true -> strings.statusActive
                                else -> strings.statusStandby
                            }
                        }",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (signal?.isActive == true) SignalCallGreen else SignalWaitYellow
                    )
                }
            }

            // Countdown Pill
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(ObsidianNight)
                    .border(1.dp, SubtleBorderBlue, RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Text(
                    text = countdownText,
                    style = MaterialTheme.typography.labelMedium,
                    color = NeonCyan
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        // Main Signal Direction Banner
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(dimBg)
                .border(1.dp, accentColor, RoundedCornerShape(12.dp))
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = when (direction) {
                        SignalDirection.CALL -> Icons.Default.ArrowUpward
                        SignalDirection.PUT -> Icons.Default.ArrowDownward
                        SignalDirection.WAIT -> Icons.Default.HourglassTop
                    },
                    contentDescription = directionText,
                    tint = accentColor,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        text = strings.labelSignal,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                    Text(
                        text = directionText,
                        style = MaterialTheme.typography.headlineMedium,
                        color = accentColor,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${signal?.confidence ?: 0}%",
                    style = MaterialTheme.typography.displaySmall,
                    color = accentColor
                )
                Text(
                    text = tierLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        // Visual Confidence Percentage Meter
        LinearProgressIndicator(
            progress = { ((signal?.confidence ?: 0) / 100f).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = accentColor,
            trackColor = ObsidianNight
        )

        Spacer(Modifier.height(12.dp))

        // Structured Key/Value Institutional Telemetry Grid
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(ObsidianNight.copy(alpha = 0.75f))
                .border(1.dp, SubtleBorderBlue, RoundedCornerShape(10.dp))
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            SignalRow(strings.labelMarket, signal?.marketName ?: "—")
            SignalRow(strings.labelFlags, signal?.flags ?: "—")
            SignalRow(
                strings.labelDuration,
                when (signal?.duration) {
                    SignalDuration.M1 -> strings.duration1m
                    SignalDuration.M2 -> strings.duration2m
                    SignalDuration.M3 -> strings.duration3m
                    SignalDuration.M5 -> strings.duration5m
                    null -> "—"
                }
            )
            SignalRow(
                strings.labelEntryPrice,
                signal?.entryPrice?.let { "%.${priceDecimals}f".format(it) } ?: "Unavailable",
                valueColor = NeonCyan
            )
            SignalRow(strings.labelSignalTime, signalTimeText)
        }

        // Indicator Confluence Rationale
        if (!signal?.rationaleBullets.isNullOrEmpty()) {
            Spacer(Modifier.height(10.dp))
            signal?.rationaleBullets?.forEach { bullet ->
                Text(
                    text = "• $bullet",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }

        // AI Commentary Card (Transparently labeled when Firebase AI Logic is not enabled)
        if (aiInsight != null) {
            Spacer(Modifier.height(10.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(TerminalSurfaceElevated)
                    .border(1.dp, NeonCyan.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                    .padding(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Psychology,
                        contentDescription = null,
                        tint = NeonCyan,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "AI QUANTITATIVE NOTE",
                        style = MaterialTheme.typography.labelSmall,
                        color = NeonCyan
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = aiInsight.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextPrimary
                )
                if (aiInsight.isPlaceholder) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = strings.aiNoticeFirebaseRequired,
                        style = MaterialTheme.typography.labelSmall,
                        color = SignalWaitYellow
                    )
                }
            }
        }

        // Record Signal Button
        if (signal != null && signal.entryPrice != null && signal.direction != SignalDirection.WAIT) {
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = onRecordSignal,
                colors = ButtonDefaults.buttonColors(
                    containerColor = NeonCyan.copy(alpha = 0.16f),
                    contentColor = NeonCyan
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .border(1.dp, NeonCyan.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                    .testTag("record_signal_button")
            ) {
                Icon(Icons.Default.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(strings.logSignal, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun SignalRow(label: String, value: String, valueColor: Color = TextPrimary) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
        Text(text = value, style = MaterialTheme.typography.labelMedium, color = valueColor)
    }
}

@Composable
fun DurationSelectorRow(
    selectedDuration: SignalDuration,
    multiTimeframeSignals: Map<SignalDuration, TradingSignal>,
    strings: LocalizedStrings,
    onSelect: (SignalDuration) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        SignalDuration.entries.forEach { dur ->
            val selected = dur == selectedDuration
            val mtfSig = multiTimeframeSignals[dur]
            val dotColor = when (mtfSig?.direction) {
                SignalDirection.CALL -> SignalCallGreen
                SignalDirection.PUT -> SignalPutRed
                else -> SignalWaitYellow
            }
            val label = when (dur) {
                SignalDuration.M1 -> strings.duration1m
                SignalDuration.M2 -> strings.duration2m
                SignalDuration.M3 -> strings.duration3m
                SignalDuration.M5 -> strings.duration5m
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (selected) NeonCyan.copy(alpha = 0.18f) else TerminalSurfaceElevated)
                    .border(
                        width = if (selected) 1.5.dp else 1.dp,
                        color = if (selected) NeonCyan else SubtleBorderBlue,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .clickable { onSelect(dur) }
                    .padding(vertical = 10.dp, horizontal = 6.dp)
                    .testTag("duration_btn_${dur.minutes}m"),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (selected) NeonCyan else TextPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(dotColor)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = mtfSig?.let { "${it.direction.name} ${it.confidence}%" } ?: "...",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
