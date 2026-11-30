package com.jaalbol.app.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jaalbol.app.data.SampleCoastalData
import com.jaalbol.app.data.local.CatchEntryEntity
import com.jaalbol.app.model.AppLanguage
import com.jaalbol.app.model.AppModule
import com.jaalbol.app.model.AssistantResponseCard
import com.jaalbol.app.model.SafetyLevel
import com.jaalbol.app.ui.theme.CautionAmber
import com.jaalbol.app.ui.theme.CautionAmberBg
import com.jaalbol.app.ui.theme.DangerRed
import com.jaalbol.app.ui.theme.DangerRedBg
import com.jaalbol.app.ui.theme.OceanDeep
import com.jaalbol.app.ui.theme.OceanTeal
import com.jaalbol.app.ui.theme.SafeGreen
import com.jaalbol.app.ui.theme.SafeGreenBg
import com.jaalbol.app.ui.theme.UnavailableSlate
import com.jaalbol.app.ui.theme.UnavailableSlateBg
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    state: JaalBolUiState,
    catchEntries: List<CatchEntryEntity>,
    isListening: Boolean,
    isSpeaking: Boolean,
    partialTranscript: String,
    onMicClick: () -> Unit,
    onOpenModule: (AppModule) -> Unit,
    onOpenLanguagePicker: (Boolean) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onToggleOffline: () -> Unit,
    onSampleQuery: (String) -> Unit,
    onReplayVoice: () -> Unit,
    onDismissCard: () -> Unit,
    onConfirmCatch: () -> Unit,
    onCancelCatch: () -> Unit,
    onSyncEntries: () -> Unit,
    onDeleteEntry: (Long) -> Unit
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            MinimalTopBar(
                state = state,
                onBackHome = { onOpenModule(AppModule.HOME) },
                onToggleOffline = onToggleOffline,
                onOpenLanguagePicker = { onOpenLanguagePicker(true) }
            )
        },
        bottomBar = {
            VoiceControlBar(
                language = state.selectedLanguage,
                isListening = isListening,
                isSpeaking = isSpeaking,
                partialTranscript = partialTranscript,
                onMicClick = onMicClick
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            state.responseCard?.let { card ->
                item(key = "response_card") {
                    ActiveResponseSection(
                        card = card,
                        onReplay = onReplayVoice,
                        onDismiss = onDismissCard,
                        onConfirmCatch = onConfirmCatch,
                        onCancelCatch = onCancelCatch
                    )
                }
            }

            when (state.activeModule) {
                AppModule.HOME -> {
                    val defaultHarbour = SampleCoastalData.defaultHarbourForLanguage(state.selectedLanguage)
                    val defaultWeather = SampleCoastalData.getWeather(defaultHarbour.id)
                    val defaultFish = SampleCoastalData.defaultFishForLanguage(state.selectedLanguage)
                    val defaultPrice = SampleCoastalData.comparePrices(defaultFish.id, defaultHarbour.id)
                    val todayTotal = catchEntries.sumOf { it.totalInr }
                    val pendingSyncCount = catchEntries.count { !it.isSynced }

                    item(key = "home_safety") {
                        val badge = when (defaultWeather?.safetyLevel) {
                            SafetyLevel.SAFE -> "Safe" to SafeGreen
                            SafetyLevel.CAUTION -> "Caution" to CautionAmber
                            SafetyLevel.DO_NOT_SAIL -> "Do Not Sail" to DangerRed
                            else -> "Check Sea" to UnavailableSlate
                        }
                        ModuleOptionCard(
                            icon = Icons.Rounded.Waves,
                            title = "Sea & Weather Safety",
                            subtitle = "${defaultHarbour.name} • Tap or ask about sea",
                            badgeText = badge.first,
                            badgeColor = badge.second,
                            onClick = { onOpenModule(AppModule.SAFETY) }
                        )
                    }

                    item(key = "home_prices") {
                        val priceText = defaultPrice.primaryQuote?.let { "₹${it.pricePerKgInr}/kg" } ?: "Check"
                        ModuleOptionCard(
                            icon = Icons.Rounded.Storefront,
                            title = "Daily Fish Prices",
                            subtitle = "${defaultFish.displayName} • Compare nearby harbours",
                            badgeText = priceText,
                            badgeColor = OceanTeal,
                            onClick = { onOpenModule(AppModule.PRICES) }
                        )
                    }

                    item(key = "home_earnings") {
                        val badge = if (pendingSyncCount > 0) {
                            "₹$todayTotal • $pendingSyncCount offline"
                        } else {
                            "₹$todayTotal"
                        }
                        ModuleOptionCard(
                            icon = Icons.Rounded.AccountBalanceWallet,
                            title = "Catch & Earnings",
                            subtitle = "Speak your catch to log daily total",
                            badgeText = badge,
                            badgeColor = OceanDeep,
                            onClick = { onOpenModule(AppModule.EARNINGS) }
                        )
                    }

                    item(key = "home_examples") {
                        QuickVoiceExamplesCard(
                            title = "Try saying (or tap)",
                            examples = listOf(
                                "Aaj Malpe-te samudra kemon?",
                                "Aaj Digha-y ilish-er dam koto?",
                                "I caught 20 kg of Hilsa and sold it for ₹600 per kg"
                            ),
                            onSelectExample = onSampleQuery
                        )
                    }
                }

                AppModule.SAFETY -> {
                    item(key = "safety_examples") {
                        QuickVoiceExamplesCard(
                            title = "Ask about any harbour",
                            examples = listOf(
                                "How is the sea today near Malpe?",
                                "Aaj Digha-y samudra kemon?",
                                "Nagapattinam sea weather"
                            ),
                            onSelectExample = onSampleQuery
                        )
                    }
                    items(SampleCoastalData.harbours, key = { it.id }) { harbour ->
                        val weather = SampleCoastalData.getWeather(harbour.id)
                        HarbourWeatherRow(
                            harbourName = harbour.name,
                            stateName = harbour.state,
                            weather = weather,
                            onClick = { onSampleQuery("How is the sea today near ${harbour.name}?") }
                        )
                    }
                }

                AppModule.PRICES -> {
                    item(key = "price_examples") {
                        QuickVoiceExamplesCard(
                            title = "Ask for market prices",
                            examples = listOf(
                                "Aaj Hilsa ka market price koto?",
                                "What is today's price of Hilsa in Digha?",
                                "Sardine price in Kochi"
                            ),
                            onSelectExample = onSampleQuery
                        )
                    }
                    items(SampleCoastalData.fishSpecies, key = { it.id }) { fish ->
                        val defaultHarbour = SampleCoastalData.defaultHarbourForLanguage(state.selectedLanguage)
                        val comp = SampleCoastalData.comparePrices(fish.id, defaultHarbour.id)
                        FishSummaryRow(
                            fishName = fish.displayName,
                            bestQuoteText = comp.allQuotes.firstOrNull()?.let {
                                "Best: ₹${it.pricePerKgInr}/kg at ${it.harbourName}"
                            } ?: "Data unavailable",
                            updatedLabel = comp.allQuotes.firstOrNull()?.updatedAtLabel ?: "-",
                            onClick = { onSampleQuery("What is today's price of ${fish.displayName} in ${defaultHarbour.name}?") }
                        )
                    }
                }

                AppModule.EARNINGS -> {
                    val totalEarnings = catchEntries.sumOf { it.totalInr }
                    val pendingCount = catchEntries.count { !it.isSynced }

                    item(key = "earnings_summary") {
                        EarningsSummaryCard(
                            totalEarnings = totalEarnings,
                            entryCount = catchEntries.size,
                            pendingSyncCount = pendingCount,
                            onSyncClick = onSyncEntries
                        )
                    }

                    item(key = "earnings_examples") {
                        QuickVoiceExamplesCard(
                            title = "Speak to log a sale",
                            examples = listOf(
                                "I caught 20 kg of Hilsa and sold it for ₹600 per kg",
                                "Sold 15 kg Mackerel at ₹240 per kg"
                            ),
                            onSelectExample = onSampleQuery
                        )
                    }

                    if (catchEntries.isEmpty()) {
                        item(key = "earnings_empty") {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Text(
                                    text = "No catch logged yet. Tap the mic and say your catch weight and price.",
                                    modifier = Modifier.padding(18.dp),
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        items(catchEntries, key = { it.id }) { entry ->
                            CatchEntryRow(
                                entry = entry,
                                onDelete = { onDeleteEntry(entry.id) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (state.showLanguagePicker) {
        ModalBottomSheet(onDismissRequest = { onOpenLanguagePicker(false) }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Select Language",
                    style = MaterialTheme.typography.titleLarge,
                    color = OceanDeep
                )
                AppLanguage.entries.forEach { lang ->
                    val selected = lang == state.selectedLanguage
                    Surface(
                        onClick = { onSelectLanguage(lang) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) OceanDeep.copy(alpha = 0.10f) else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, if (selected) OceanDeep else Color(0xFFD6E0EA))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = lang.nativeName,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = OceanDeep
                                )
                                Text(
                                    text = "${lang.englishName} • ${lang.regionHint}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Selected",
                                    tint = OceanDeep
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun MinimalTopBar(
    state: JaalBolUiState,
    onBackHome: () -> Unit,
    onToggleOffline: () -> Unit,
    onOpenLanguagePicker: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (state.activeModule != AppModule.HOME) {
                    IconButton(onClick = onBackHome) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back to Home",
                            tint = OceanDeep
                        )
                    }
                }
                Text(
                    text = when (state.activeModule) {
                        AppModule.HOME -> "Jaal Bol"
                        AppModule.SAFETY -> "Sea Safety"
                        AppModule.PRICES -> "Fish Prices"
                        AppModule.EARNINGS -> "Catch & Earnings"
                    },
                    style = MaterialTheme.typography.titleLarge,
                    color = OceanDeep,
                    modifier = Modifier.padding(start = if (state.activeModule == AppModule.HOME) 6.dp else 0.dp)
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = state.isOffline,
                    onClick = onToggleOffline,
                    label = {
                        Text(
                            text = if (state.isOffline) "Offline" else "Cached",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = if (state.isOffline) Icons.Rounded.CloudOff else Icons.Rounded.CloudDone,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                )
                FilterChip(
                    selected = false,
                    onClick = onOpenLanguagePicker,
                    label = {
                        Text(
                            text = state.selectedLanguage.nativeName,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Translate,
                            contentDescription = "Change Language",
                            modifier = Modifier.size(16.dp)
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun ActiveResponseSection(
    card: AssistantResponseCard,
    onReplay: () -> Unit,
    onDismiss: () -> Unit,
    onConfirmCatch: () -> Unit,
    onCancelCatch: () -> Unit
) {
    when (card) {
        is AssistantResponseCard.SafetyCard -> {
            val level = card.weather?.safetyLevel ?: SafetyLevel.UNAVAILABLE
            val (bg, fg, label) = when (level) {
                SafetyLevel.SAFE -> Triple(SafeGreenBg, SafeGreen, "SAFE TO SAIL")
                SafetyLevel.CAUTION -> Triple(CautionAmberBg, CautionAmber, "CAUTION")
                SafetyLevel.DO_NOT_SAIL -> Triple(DangerRedBg, DangerRed, "DO NOT SAIL")
                SafetyLevel.UNAVAILABLE -> Triple(UnavailableSlateBg, UnavailableSlate, "DATA UNAVAILABLE")
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = bg),
                border = BorderStroke(1.5.dp, fg)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = fg,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = label,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Row {
                            IconButton(onClick = onReplay) {
                                Icon(Icons.Rounded.VolumeUp, contentDescription = "Replay voice", tint = fg)
                            }
                            IconButton(onClick = onDismiss) {
                                Icon(Icons.Rounded.Close, contentDescription = "Close", tint = fg)
                            }
                        }
                    }

                    Text(
                        text = card.weather?.harbourName ?: card.requestedHarbourName,
                        style = MaterialTheme.typography.titleLarge,
                        color = fg
                    )

                    card.weather?.let { w ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            MetricBlock("Wind", "${w.windSpeedKmh} km/h", fg)
                            MetricBlock("Waves", "${w.waveHeightMeters} m", fg)
                            MetricBlock("Rain", "${w.rainfallMm} mm", fg)
                        }
                        Text(
                            text = "${w.warningNote} • Updated ${w.updatedAtLabel}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = fg
                        )
                    } ?: Text(
                        text = card.spokenMessage,
                        style = MaterialTheme.typography.bodyLarge,
                        color = fg
                    )
                }
            }
        }

        is AssistantResponseCard.PriceCard -> {
            val primary = card.comparison.primaryQuote
            val nearby = card.comparison.bestNearbyQuote
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.5.dp, OceanTeal)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = card.comparison.fishName,
                            style = MaterialTheme.typography.titleLarge,
                            color = OceanDeep
                        )
                        Row {
                            IconButton(onClick = onReplay) {
                                Icon(Icons.Rounded.VolumeUp, contentDescription = "Replay voice", tint = OceanTeal)
                            }
                            IconButton(onClick = onDismiss) {
                                Icon(Icons.Rounded.Close, contentDescription = "Close", tint = OceanTeal)
                            }
                        }
                    }

                    if (primary != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            PriceBox(
                                harbour = primary.harbourName,
                                price = primary.pricePerKgInr,
                                updated = primary.updatedAtLabel,
                                isBest = nearby == null || primary.pricePerKgInr >= nearby.pricePerKgInr,
                                modifier = Modifier.weight(1f)
                            )
                            if (nearby != null) {
                                PriceBox(
                                    harbour = nearby.harbourName,
                                    price = nearby.pricePerKgInr,
                                    updated = nearby.updatedAtLabel,
                                    isBest = nearby.pricePerKgInr > primary.pricePerKgInr,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                    Text(
                        text = card.spokenMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        is AssistantResponseCard.CatchConfirmCard -> {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFECF6FF)),
                border = BorderStroke(1.5.dp, OceanDeep)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Confirm Catch Entry",
                            style = MaterialTheme.typography.titleMedium,
                            color = OceanDeep
                        )
                        IconButton(onClick = onReplay) {
                            Icon(Icons.Rounded.VolumeUp, contentDescription = "Replay voice", tint = OceanDeep)
                        }
                    }
                    Text(
                        text = "₹${card.draft.totalInr}",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = OceanDeep
                    )
                    Text(
                        text = "${card.draft.quantityKg} kg ${card.draft.fishName} × ₹${card.draft.pricePerKgInr}/kg • ${card.draft.harbourName}",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = onCancelCatch,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Text("Cancel", fontWeight = FontWeight.SemiBold)
                        }
                        Button(
                            onClick = onConfirmCatch,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SafeGreen)
                        ) {
                            Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Save", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        is AssistantResponseCard.InfoCard -> {
            val borderColor = if (card.isWarning) CautionAmber else OceanDeep
            val bgColor = if (card.isWarning) CautionAmberBg else MaterialTheme.colorScheme.surface
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = bgColor),
                border = BorderStroke(1.dp, borderColor)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (card.isWarning) {
                                Icon(
                                    imageVector = Icons.Rounded.WarningAmber,
                                    contentDescription = null,
                                    tint = CautionAmber,
                                    modifier = Modifier
                                        .size(18.dp)
                                        .padding(end = 4.dp)
                                )
                            }
                            Text(
                                text = card.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (card.isWarning) CautionAmber else OceanDeep
                            )
                        }
                        Text(
                            text = card.body,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Dismiss")
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricBlock(label: String, value: String, color: Color) {
    Column {
        Text(text = label, fontSize = 12.sp, color = color.copy(alpha = 0.8f))
        Text(text = value, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = color)
    }
}

@Composable
private fun PriceBox(
    harbour: String,
    price: Int,
    updated: String,
    isBest: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = if (isBest) SafeGreenBg else MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, if (isBest) SafeGreen else Color.Transparent)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = harbour,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = OceanDeep,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "₹$price/kg",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = if (isBest) SafeGreen else OceanDeep
            )
            Text(
                text = updated,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ModuleOptionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    badgeText: String,
    badgeColor: Color,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, Color(0xFFD6E0EA)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = badgeColor.copy(alpha = 0.12f),
                modifier = Modifier.size(52.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = badgeColor,
                    modifier = Modifier.padding(12.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = OceanDeep
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = badgeColor.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = badgeText,
                        color = badgeColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun QuickVoiceExamplesCard(
    title: String,
    examples: List<String>,
    onSelectExample: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = OceanDeep
            )
            examples.forEach { example ->
                Surface(
                    onClick = { onSelectExample(example) },
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, Color(0xFFD6E0EA))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "\"$example\"",
                            style = MaterialTheme.typography.bodyMedium,
                            color = OceanDeep,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.Rounded.VolumeUp,
                            contentDescription = "Try phrase",
                            tint = OceanTeal,
                            modifier = Modifier
                                .padding(start = 8.dp)
                                .size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HarbourWeatherRow(
    harbourName: String,
    stateName: String,
    weather: com.jaalbol.app.model.HarbourWeather?,
    onClick: () -> Unit
) {
    val (label, bg, fg) = when (weather?.safetyLevel) {
        SafetyLevel.SAFE -> Triple("Safe", SafeGreenBg, SafeGreen)
        SafetyLevel.CAUTION -> Triple("Caution", CautionAmberBg, CautionAmber)
        SafetyLevel.DO_NOT_SAIL -> Triple("Do Not Sail", DangerRedBg, DangerRed)
        else -> Triple("Unavailable", UnavailableSlateBg, UnavailableSlate)
    }

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, Color(0xFFDCE4EC))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = harbourName, style = MaterialTheme.typography.titleMedium, color = OceanDeep)
                Text(
                    text = if (weather != null) {
                        "$stateName • Wind ${weather.windSpeedKmh} km/h • Waves ${weather.waveHeightMeters} m"
                    } else {
                        "$stateName • Live weather unavailable"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Surface(color = bg, shape = RoundedCornerShape(8.dp)) {
                Text(
                    text = label,
                    color = fg,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }
    }
}

@Composable
private fun FishSummaryRow(
    fishName: String,
    bestQuoteText: String,
    updatedLabel: String,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, Color(0xFFDCE4EC))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = fishName, style = MaterialTheme.typography.titleMedium, color = OceanDeep)
                Text(
                    text = bestQuoteText,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = SafeGreen
                )
                Text(
                    text = "Updated $updatedLabel",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun EarningsSummaryCard(
    totalEarnings: Int,
    entryCount: Int,
    pendingSyncCount: Int,
    onSyncClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = OceanDeep)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "Total Earnings",
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.8f)
                )
                Text(
                    text = "₹$totalEarnings",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "$entryCount entries • $pendingSyncCount pending sync",
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }
            if (pendingSyncCount > 0) {
                TextButton(
                    onClick = onSyncClick,
                    colors = ButtonDefaults.textButtonColors(
                        containerColor = Color.White.copy(alpha = 0.16f),
                        contentColor = Color.White
                    )
                ) {
                    Icon(Icons.Rounded.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Sync", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun CatchEntryRow(
    entry: CatchEntryEntity,
    onDelete: () -> Unit
) {
    val formatter = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
    val timeText = formatter.format(Date(entry.createdAtMillis))

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, Color(0xFFDCE4EC))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "${entry.fishName} • ₹${entry.totalInr}",
                    style = MaterialTheme.typography.titleMedium,
                    color = OceanDeep
                )
                Text(
                    text = "${entry.quantityKg} kg @ ₹${entry.pricePerKgInr}/kg • ${entry.harbourName}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "$timeText • ${if (entry.isSynced) "Synced" else "Saved Offline"}",
                    fontSize = 12.sp,
                    color = if (entry.isSynced) SafeGreen else CautionAmber,
                    fontWeight = FontWeight.Medium
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete entry",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun VoiceControlBar(
    language: AppLanguage,
    isListening: Boolean,
    isSpeaking: Boolean,
    partialTranscript: String,
    onMicClick: () -> Unit
) {
    val pulseTransition = rememberInfiniteTransition(label = "mic_pulse")
    val scale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isListening) 1.10f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 700),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mic_scale"
    )
    val micColor by animateColorAsState(
        targetValue = if (isListening) DangerRed else OceanDeep,
        label = "mic_color"
    )

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 8.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (isListening && partialTranscript.isNotBlank()) {
                Text(
                    text = "\"$partialTranscript\"",
                    style = MaterialTheme.typography.bodyMedium,
                    color = OceanDeep,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            } else {
                Text(
                    text = when {
                        isListening -> "Listening in ${language.nativeName}... Tap to stop"
                        isSpeaking -> "Speaking in ${language.nativeName}..."
                        else -> "Tap mic & speak in ${language.nativeName}"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }

            Box(contentAlignment = Alignment.Center) {
                Surface(
                    onClick = onMicClick,
                    shape = CircleShape,
                    color = micColor,
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .size(72.dp)
                        .scale(scale)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(micColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isListening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                            contentDescription = if (isListening) "Stop listening" else "Start speaking",
                            tint = Color.White,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }
            }
        }
    }
}
