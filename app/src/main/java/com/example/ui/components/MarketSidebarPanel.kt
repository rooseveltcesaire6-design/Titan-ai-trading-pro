package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.catalog.MarketCatalog
import com.example.domain.model.MarketAvailability
import com.example.domain.model.MarketCategory
import com.example.domain.model.MarketInstrument
import com.example.domain.model.MarketQuoteState
import com.example.i18n.LocalizedStrings
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.SignalCallGreen
import com.example.ui.theme.SignalPutRed
import com.example.ui.theme.SignalWaitYellow
import com.example.ui.theme.SubtleBorderBlue
import com.example.ui.theme.TerminalSurface
import com.example.ui.theme.TerminalSurfaceElevated
import com.example.ui.theme.TerminalSurfaceHighlight
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun MarketSidebarPanel(
    selectedMarketId: String,
    quotesMap: Map<String, MarketQuoteState>,
    favoriteIds: List<String>,
    searchQuery: String,
    selectedCategory: MarketCategory,
    favoritesOnly: Boolean,
    strings: LocalizedStrings,
    onSearchChange: (String) -> Unit,
    onSelectCategory: (MarketCategory) -> Unit,
    onToggleFavoritesFilter: () -> Unit,
    onToggleFavoriteMarket: (String) -> Unit,
    onSelectMarket: (MarketInstrument) -> Unit,
    modifier: Modifier = Modifier,
    instrumentsOverride: List<MarketInstrument>? = null
) {
    val baseList = instrumentsOverride ?: MarketCatalog.allMarkets
    val filtered = baseList.filter { item ->
        val matchesCategory = instrumentsOverride != null ||
            selectedCategory == MarketCategory.ALL ||
            item.category == selectedCategory
        val matchesFav = !favoritesOnly || favoriteIds.contains(item.id)
        val q = searchQuery.trim().lowercase()
        val matchesSearch = q.isEmpty() ||
            item.displayName.lowercase().contains(q) ||
            item.symbolCode.lowercase().contains(q) ||
            item.category.label.lowercase().contains(q)
        matchesCategory && matchesFav && matchesSearch
    }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(TerminalSurface)
            .border(1.dp, SubtleBorderBlue, RoundedCornerShape(16.dp))
            .padding(10.dp)
    ) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            placeholder = { Text(strings.searchMarketsHint, style = MaterialTheme.typography.bodySmall, color = TextMuted) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = NeonCyan) },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = NeonCyan,
                unfocusedBorderColor = SubtleBorderBlue,
                focusedContainerColor = ObsidianNight,
                unfocusedContainerColor = ObsidianNight,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary
            ),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth().testTag("market_search_input")
        )

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilterChip(
                selected = favoritesOnly,
                onClick = onToggleFavoritesFilter,
                label = { Text("★ ${strings.favoritesOnly}", style = MaterialTheme.typography.labelSmall) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = SignalWaitYellow.copy(alpha = 0.2f),
                    selectedLabelColor = SignalWaitYellow,
                    containerColor = TerminalSurfaceElevated,
                    labelColor = TextSecondary
                )
            )
            if (instrumentsOverride == null) {
                MarketCategory.entries.forEach { cat ->
                    val isSel = cat == selectedCategory
                    FilterChip(
                        selected = isSel,
                        onClick = { onSelectCategory(cat) },
                        label = { Text(cat.label, style = MaterialTheme.typography.labelSmall) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NeonCyan.copy(alpha = 0.2f),
                            selectedLabelColor = NeonCyan,
                            containerColor = TerminalSurfaceElevated,
                            labelColor = TextSecondary
                        )
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.fillMaxWidth().weight(1f, fill = false),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(filtered, key = { it.id }) { instrument ->
                val quote = quotesMap[instrument.id]
                val isSelected = instrument.id == selectedMarketId
                val isFav = favoriteIds.contains(instrument.id)
                MarketListRow(
                    instrument = instrument,
                    quote = quote,
                    isSelected = isSelected,
                    isFavorite = isFav,
                    onClick = { onSelectMarket(instrument) },
                    onToggleFavorite = { onToggleFavoriteMarket(instrument.id) }
                )
            }
        }
    }
}

@Composable
fun MarketListRow(
    instrument: MarketInstrument,
    quote: MarketQuoteState?,
    isSelected: Boolean,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    val bg = if (isSelected) TerminalSurfaceHighlight else ObsidianNight.copy(alpha = 0.72f)
    val borderColor = if (isSelected) NeonCyan else SubtleBorderBlue

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .border(1.dp, borderColor, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp)
            .testTag("market_row_${instrument.id}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Text(text = instrument.flags, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.width(8.dp))
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = instrument.displayName,
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                    if (instrument.isOtc) {
                        Spacer(Modifier.width(5.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(NeonCyan.copy(alpha = 0.14f))
                                .padding(horizontal = 4.dp, vertical = 1.dp)
                        ) {
                            Text("OTC", style = MaterialTheme.typography.labelSmall, color = NeonCyan)
                        }
                    }
                }
                val statusLabel = when (quote?.availability) {
                    MarketAvailability.VERIFIED_LIVE -> "LIVE"
                    MarketAvailability.VERIFIED_SPOT_REF_FOR_OTC -> "SPOT REF"
                    MarketAvailability.OTC_FEED_UNAVAILABLE -> "OTC UNAVAIL"
                    MarketAvailability.INSUFFICIENT_DATA -> "CLOSED"
                    MarketAvailability.ERROR -> "OFFLINE"
                    null -> instrument.category.label
                }
                val statusColor = when (quote?.availability) {
                    MarketAvailability.VERIFIED_LIVE -> SignalCallGreen
                    MarketAvailability.VERIFIED_SPOT_REF_FOR_OTC -> NeonCyan
                    MarketAvailability.OTC_FEED_UNAVAILABLE,
                    MarketAvailability.INSUFFICIENT_DATA -> SignalWaitYellow
                    MarketAvailability.ERROR -> SignalPutRed
                    null -> TextMuted
                }
                Text(
                    text = statusLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = statusColor
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(horizontalAlignment = Alignment.End) {
                val priceText = quote?.lastPrice?.let { "%.${instrument.priceDecimals}f".format(it) } ?: "—"
                Text(
                    text = priceText,
                    style = MaterialTheme.typography.labelMedium,
                    color = TextPrimary
                )
                val pct = quote?.changePercent24h
                if (pct != null) {
                    Text(
                        text = "${if (pct >= 0) "+" else ""}%.2f%%".format(pct),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (pct >= 0) SignalCallGreen else SignalPutRed
                    )
                }
            }
            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier.size(36.dp).testTag("fav_btn_${instrument.id}")
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Default.Star else Icons.Outlined.StarOutline,
                    contentDescription = "Favorite ${instrument.displayName}",
                    tint = if (isFavorite) SignalWaitYellow else TextMuted,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
