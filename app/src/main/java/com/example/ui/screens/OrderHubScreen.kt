package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.MassOrderParsedLine
import com.example.data.model.PromoPackage
import com.example.data.model.SmmService
import com.example.data.network.SecurityValidators
import com.example.ui.components.CompletionModalDialog
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorBanner
import com.example.ui.components.FintechCard
import com.example.ui.components.LoopInputField
import com.example.ui.components.LoopPrimaryButton
import com.example.ui.components.PastelIconBox
import com.example.ui.components.PresetPill
import com.example.ui.components.platformVisuals
import com.example.ui.theme.LocalFintechColors
import com.example.ui.theme.TabularMoneyCenterStyle
import com.example.ui.theme.TabularMoneyStyle
import com.example.ui.theme.TabularMonoSmallStyle
import com.example.ui.viewmodel.BoostUpUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderHubScreen(
    state: BoostUpUiState,
    initialPlatform: String = "All",
    initialMode: Int = 0,
    onBackToHome: () -> Unit,
    onNavigateToWallet: () -> Unit,
    onRefreshCatalog: () -> Unit,
    onPlaceSingleOrder: (SmmService, String, Int, String?, Boolean, Int, Int, () -> Unit) -> Unit,
    onPlacePromoOrder: (PromoPackage, String, Int, () -> Unit) -> Unit,
    onSubmitMassOrders: (List<MassOrderParsedLine>) -> Unit
) {
    var modeIndex by rememberSaveable { mutableIntStateOf(initialMode) }
    var selectedPlatform by rememberSaveable { mutableStateOf(initialPlatform) }
    var selectedServiceId by rememberSaveable { mutableStateOf("") }
    var showServiceSheet by remember { mutableStateOf(false) }

    var linkInput by rememberSaveable { mutableStateOf("") }
    var quantityInput by rememberSaveable { mutableStateOf("1000") }
    var commentsInput by rememberSaveable { mutableStateOf("") }
    var dripFeedEnabled by rememberSaveable { mutableStateOf(false) }
    var dripRunsInput by rememberSaveable { mutableStateOf("3") }
    var dripIntervalInput by rememberSaveable { mutableStateOf("30") }

    var massOrderText by rememberSaveable { mutableStateOf("") }
    var activePromo by remember { mutableStateOf<PromoPackage?>(null) }
    var promoLinkInput by rememberSaveable { mutableStateOf("") }
    var completionSummary by remember { mutableStateOf<Pair<String, String>?>(null) }

    LaunchedEffect(initialPlatform, initialMode) {
        selectedPlatform = initialPlatform
        modeIndex = initialMode
        selectedServiceId = ""
    }

    val clipboard = LocalClipboardManager.current
    val semantics = LocalFintechColors.current

    val platforms by remember(state.services) {
        derivedStateOf {
            val found = state.services.map { it.platform.ifBlank { "Other" } }.distinct().sorted()
            listOf("All") + found
        }
    }

    val filteredServices by remember(state.services, selectedPlatform) {
        derivedStateOf {
            if (selectedPlatform == "All") state.services
            else state.services.filter { svc ->
                val sp = svc.platform.lowercase()
                if (selectedPlatform.equals("X", true)) sp == "x" || "twitter" in sp
                else selectedPlatform.lowercase() in sp
            }
        }
    }

    val selectedService = remember(filteredServices, state.services, selectedServiceId) {
        filteredServices.firstOrNull { it.id == selectedServiceId }
            ?: filteredServices.firstOrNull()
            ?: state.services.firstOrNull()
    }

    val parsedQty = quantityInput.replace(",", "").toIntOrNull() ?: 0
    val parsedRuns = if (dripFeedEnabled) (dripRunsInput.toIntOrNull() ?: 1).coerceIn(1, 20) else 1
    val parsedInterval = (dripIntervalInput.toIntOrNull() ?: 30).coerceIn(5, 1440)
    val estimatedCost = selectedService?.calculateCost(parsedQty, parsedRuns) ?: 0.0
    val userBalance = state.profile?.balance ?: 0.0
    val insufficientFunds = estimatedCost > userBalance && estimatedCost > 0.0

    val massParsed by remember(massOrderText, state.services) {
        derivedStateOf { SecurityValidators.parseMassOrders(massOrderText, state.services) }
    }
    val massTotalCost = remember(massParsed) {
        massParsed.filter { it.error == null }.sumOf { it.estimatedCost }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Clean centered header (Row 3 Col 3 & Row 4 Col 3)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onBackToHome,
                    shape = CircleShape,
                    color = semantics.subtleSurface,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back to Home",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Text(
                    text = when (modeIndex) {
                        1 -> "Promo Bundles"
                        2 -> "Mass Order"
                        else -> "New Order"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    onClick = onNavigateToWallet,
                    shape = RoundedCornerShape(999.dp),
                    color = semantics.pastelViolet.bg
                ) {
                    Text(
                        text = SecurityValidators.formatGhs(userBalance),
                        style = TabularMoneyStyle,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            // Soft capsule mode selector
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = semantics.subtleSurface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf("Single", "Promos", "Mass").forEachIndexed { idx, label ->
                        val active = modeIndex == idx
                        Surface(
                            onClick = { modeIndex = idx },
                            shape = RoundedCornerShape(999.dp),
                            color = if (active) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surface.copy(alpha = 0f),
                            shadowElevation = if (active) 1.dp else 0.dp,
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp)
                                .testTag("mode_tab_$idx")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                    color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            if (state.catalogError != null) {
                ErrorBanner(message = state.catalogError, onRetry = onRefreshCatalog)
            }

            when (modeIndex) {
                0 -> {
                    // Platform Pill Strip
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(platforms) { platform ->
                            PresetPill(
                                label = platform,
                                selected = selectedPlatform.equals(platform, true),
                                onClick = {
                                    selectedPlatform = platform
                                    selectedServiceId = ""
                                }
                            )
                        }
                    }

                    if (state.isLoadingCatalog && state.services.isEmpty()) {
                        FintechCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 22.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Text("Loading live services...")
                            }
                        }
                    } else if (selectedService == null) {
                        EmptyStateCard(
                            icon = Icons.Rounded.Inventory2,
                            title = "No Services in $selectedPlatform",
                            description = "Pick another platform or refresh the live catalog.",
                            actionLabel = "Refresh Catalog",
                            onAction = onRefreshCatalog
                        )
                    } else {
                        val (platIcon, platPastel) = platformVisuals(selectedService.platform)

                        // Service Selector Row (Row 3 Col 3 "Send Via" style!)
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Selected Service",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Surface(
                                onClick = { showServiceSheet = true },
                                shape = RoundedCornerShape(18.dp),
                                color = semantics.subtleSurface,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("service_picker_card")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    PastelIconBox(
                                        icon = platIcon,
                                        colors = platPastel,
                                        size = 46.dp,
                                        cornerRadius = 14.dp
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = selectedService.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "${SecurityValidators.formatRate(selectedService)} • Min ${selectedService.minQuantity}–${selectedService.maxQuantity}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Rounded.ChevronRight,
                                        contentDescription = "Change service",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        // Centered Big Cost + Preset Quantity Pills (EXACT Row 3 Col 3 & Row 5 Col 2!)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = if (dripFeedEnabled) "Total (${parsedQty * parsedRuns} across $parsedRuns runs)" else "Order Total",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = SecurityValidators.formatGhs(estimatedCost),
                                style = TabularMoneyCenterStyle,
                                color = if (insufficientFunds) semantics.danger else MaterialTheme.colorScheme.onBackground,
                                textAlign = TextAlign.Center
                            )
                            if (insufficientFunds) {
                                Text(
                                    text = "Insufficient balance — tap Top Up below",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = semantics.danger
                                )
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            val presets = listOf(100, 500, 1000, 2500, 5000).filter {
                                it in selectedService.minQuantity..selectedService.maxQuantity
                            }
                            if (presets.isNotEmpty()) {
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    contentPadding = PaddingValues(horizontal = 4.dp)
                                ) {
                                    items(presets) { preset ->
                                        PresetPill(
                                            label = if (preset >= 1000) "${preset / 1000}K" else preset.toString(),
                                            selected = parsedQty == preset,
                                            onClick = { quantityInput = preset.toString() }
                                        )
                                    }
                                }
                            }
                        }

                        // Clean Borderless Soft Inputs
                        LoopInputField(
                            label = "Target Link or Username",
                            value = linkInput,
                            onValueChange = { linkInput = it },
                            placeholder = "Paste TikTok, IG, YouTube link...",
                            leadingIcon = Icons.Outlined.Link,
                            trailingContent = {
                                IconButton(
                                    onClick = {
                                        clipboard.getText()?.text?.let { pasted ->
                                            val (cleaned, _) = SecurityValidators.sanitizeOrderLink(pasted)
                                            linkInput = cleaned ?: pasted
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.ContentPaste,
                                        contentDescription = "Paste link",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            },
                            fieldTestTag = "order_link_input"
                        )

                        LoopInputField(
                            label = "Quantity",
                            value = quantityInput,
                            onValueChange = { quantityInput = it.filter { c -> c.isDigit() } },
                            placeholder = "${selectedService.minQuantity} – ${selectedService.maxQuantity}",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            fieldTestTag = "order_quantity_input"
                        )

                        if (selectedService.requiresComments) {
                            LoopInputField(
                                label = "Custom Comments (1 per line)",
                                value = commentsInput,
                                onValueChange = { commentsInput = it },
                                placeholder = "Nice video!\nLove this content",
                                singleLine = false,
                                minLines = 3,
                                maxLines = 6,
                                fieldTestTag = "order_comments_input"
                            )
                        }

                        // Quiet Collapsible Drip-Feed Card
                        FintechCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    PastelIconBox(
                                        icon = Icons.Rounded.Schedule,
                                        colors = semantics.pastelSky,
                                        size = 38.dp,
                                        cornerRadius = 11.dp
                                    )
                                    Column {
                                        Text("Drip-Feed / Multi-Run", style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            text = "Pace delivery across timed runs",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Switch(
                                    checked = dripFeedEnabled,
                                    onCheckedChange = { dripFeedEnabled = it },
                                    modifier = Modifier.testTag("drip_feed_switch")
                                )
                            }
                            AnimatedVisibility(visible = dripFeedEnabled) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    LoopInputField(
                                        label = "Runs",
                                        value = dripRunsInput,
                                        onValueChange = { dripRunsInput = it.filter { c -> c.isDigit() } },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier.weight(1f),
                                        fieldTestTag = "drip_runs_input"
                                    )
                                    LoopInputField(
                                        label = "Interval (min)",
                                        value = dripIntervalInput,
                                        onValueChange = { dripIntervalInput = it.filter { c -> c.isDigit() } },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier.weight(1f),
                                        fieldTestTag = "drip_interval_input"
                                    )
                                }
                            }
                        }

                        // Signature Full-Pill Primary CTA (Row 3 Col 3 arrow badge!)
                        if (insufficientFunds) {
                            LoopPrimaryButton(
                                text = "Top Up Wallet First",
                                showArrowBadge = true,
                                onClick = onNavigateToWallet,
                                modifier = Modifier.testTag("insufficient_topup_button")
                            )
                        } else {
                            LoopPrimaryButton(
                                text = "Place Order • ${SecurityValidators.formatGhs(estimatedCost)}",
                                showArrowBadge = true,
                                loading = state.isSubmittingOrder,
                                enabled = linkInput.isNotBlank() && parsedQty > 0,
                                onClick = {
                                    val svcName = selectedService.name
                                    val totalText = SecurityValidators.formatGhs(estimatedCost)
                                    onPlaceSingleOrder(
                                        selectedService,
                                        linkInput,
                                        parsedQty,
                                        commentsInput.takeIf { selectedService.requiresComments },
                                        dripFeedEnabled,
                                        parsedRuns,
                                        parsedInterval
                                    ) {
                                        linkInput = ""
                                        commentsInput = ""
                                        completionSummary = "Order Placed!" to "$svcName ($parsedQty qty) for $totalText has been submitted."
                                    }
                                },
                                modifier = Modifier.testTag("place_order_button")
                            )
                        }
                    }
                }

                1 -> {
                    // Promo Bundles
                    if (state.promoPackages.isEmpty()) {
                        EmptyStateCard(
                            icon = Icons.Rounded.LocalOffer,
                            title = "No Active Promos",
                            description = "Active BoostUp GH promotion bundles appear here automatically.",
                            actionLabel = "Refresh",
                            onAction = onRefreshCatalog
                        )
                    } else {
                        state.promoPackages.forEach { promo ->
                            val (icon, pastel) = platformVisuals(promo.platform ?: "Promo")
                            FintechCard(
                                onClick = {
                                    activePromo = promo
                                    promoLinkInput = ""
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    PastelIconBox(icon = icon, colors = pastel, size = 48.dp, cornerRadius = 15.dp)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(promo.name, style = MaterialTheme.typography.titleSmall, maxLines = 2)
                                        if (!promo.description.isNullOrBlank()) {
                                            Text(
                                                text = promo.description,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = SecurityValidators.formatGhs(promo.price),
                                        style = TabularMoneyStyle,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }

                2 -> {
                    // Mass Order Composer
                    FintechCard(modifier = Modifier.fillMaxWidth()) {
                        Text("Batch Format", style = MaterialTheme.typography.titleSmall)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "One order per line: service_id | link | quantity",
                            style = TabularMonoSmallStyle,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (selectedService != null) {
                            TextButton(
                                onClick = {
                                    val sid = selectedService.apiServiceId ?: selectedService.id.take(8)
                                    val line = "$sid | https://tiktok.com/@username | ${selectedService.minQuantity}"
                                    massOrderText = if (massOrderText.isBlank()) line else "$massOrderText\n$line"
                                }
                            ) {
                                Text("+ Insert sample line")
                            }
                        }
                        LoopInputField(
                            label = "",
                            value = massOrderText,
                            onValueChange = { massOrderText = it },
                            placeholder = "service_id | https://... | 1000",
                            singleLine = false,
                            minLines = 5,
                            maxLines = 12,
                            fieldTestTag = "mass_order_input"
                        )

                        if (massParsed.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            val validCount = massParsed.count { it.error == null }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "$validCount valid of ${massParsed.size} lines",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (validCount == massParsed.size) semantics.success else semantics.warning
                                )
                                Text(
                                    text = SecurityValidators.formatGhs(massTotalCost),
                                    style = TabularMoneyStyle,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            massParsed.take(6).forEach { line ->
                                Row(
                                    modifier = Modifier.padding(vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = if (line.error == null) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                                        contentDescription = null,
                                        tint = if (line.error == null) semantics.success else semantics.danger,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = if (line.error == null) {
                                            "L${line.lineNumber}: ${line.matchedService?.name?.take(24)} × ${line.quantity}"
                                        } else {
                                            "L${line.lineNumber}: ${line.error}"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (line.error == null) MaterialTheme.colorScheme.onSurface else semantics.danger,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        LoopPrimaryButton(
                            text = "Submit Mass Order (${SecurityValidators.formatGhs(massTotalCost)})",
                            showArrowBadge = true,
                            loading = state.isSubmittingOrder,
                            enabled = massParsed.any { it.error == null },
                            onClick = { onSubmitMassOrders(massParsed) },
                            modifier = Modifier.testTag("submit_mass_order_button")
                        )

                        if (state.massOrderResults.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(14.dp))
                            HorizontalDivider(color = semantics.cardBorder)
                            Spacer(modifier = Modifier.height(10.dp))
                            state.massOrderResults.forEach { res ->
                                Text(
                                    text = "Line ${res.lineNumber}: ${if (res.success) "Done" else "Error"} — ${res.message}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (res.success) semantics.success else semantics.danger,
                                    modifier = Modifier.padding(vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Searchable Service Picker Bottom Sheet (Row 4 Col 2 Organizations list style!)
    if (showServiceSheet) {
        var searchQuery by remember { mutableStateOf("") }
        val sheetResults = remember(filteredServices, searchQuery) {
            if (searchQuery.isBlank()) filteredServices
            else filteredServices.filter {
                it.name.contains(searchQuery, ignoreCase = true) ||
                    it.platform.contains(searchQuery, ignoreCase = true) ||
                    (it.apiServiceId?.contains(searchQuery, ignoreCase = true) == true)
            }
        }
        ModalBottomSheet(
            onDismissRequest = { showServiceSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 26.dp)
            ) {
                Text("Select Service ($selectedPlatform)", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(12.dp))
                LoopInputField(
                    label = "",
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = "Search followers, likes, views...",
                    leadingIcon = Icons.Outlined.Search,
                    fieldTestTag = "service_search_input"
                )
                Spacer(modifier = Modifier.height(12.dp))
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 430.dp)
                ) {
                    items(sheetResults, key = { it.id }) { svc ->
                        val (icon, pastel) = platformVisuals(svc.platform)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedServiceId = svc.id
                                    if (parsedQty < svc.minQuantity) {
                                        quantityInput = svc.minQuantity.toString()
                                    }
                                    showServiceSheet = false
                                }
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PastelIconBox(icon = icon, colors = pastel, size = 42.dp, cornerRadius = 13.dp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = svc.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Min ${svc.minQuantity} • Max ${svc.maxQuantity}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = SecurityValidators.formatRate(svc),
                                style = TabularMoneyStyle,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        HorizontalDivider(color = semantics.cardBorder, thickness = 0.7.dp)
                    }
                }
            }
        }
    }

    // Promo Package Quick Checkout Sheet
    activePromo?.let { promo ->
        ModalBottomSheet(
            onDismissRequest = { activePromo = null },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(promo.name, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
                Text(
                    text = SecurityValidators.formatGhs(promo.price),
                    style = TabularMoneyCenterStyle,
                    color = MaterialTheme.colorScheme.primary
                )
                LoopInputField(
                    label = "Target Link",
                    value = promoLinkInput,
                    onValueChange = { promoLinkInput = it },
                    placeholder = "Paste post or profile URL",
                    leadingIcon = Icons.Outlined.Link
                )
                LoopPrimaryButton(
                    text = "Confirm Order • ${SecurityValidators.formatGhs(promo.price)}",
                    showArrowBadge = true,
                    loading = state.isSubmittingOrder,
                    enabled = promoLinkInput.isNotBlank(),
                    onClick = {
                        val pName = promo.name
                        val pPrice = SecurityValidators.formatGhs(promo.price)
                        onPlacePromoOrder(promo, promoLinkInput, promo.quantity ?: 100) {
                            activePromo = null
                            completionSummary = "Promo Ordered!" to "$pName ($pPrice) has been submitted."
                        }
                    }
                )
            }
        }
    }

    // Design Sheet "Done!" Completion Modal
    completionSummary?.let { (title, msg) ->
        CompletionModalDialog(
            title = title,
            message = msg,
            buttonLabel = "Back to Home",
            onDismiss = {
                completionSummary = null
                onBackToHome()
            }
        )
    }
}
