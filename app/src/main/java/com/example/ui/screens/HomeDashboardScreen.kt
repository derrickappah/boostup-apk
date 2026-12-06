package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.SettingsBrightness
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.ThemeMode
import com.example.data.network.SecurityValidators
import com.example.ui.components.AmountPill
import com.example.ui.components.ErrorBanner
import com.example.ui.components.FloatingWhiteCard
import com.example.ui.components.OperationPastelTile
import com.example.ui.components.PastelIconBox
import com.example.ui.components.PlatformIconBadge
import com.example.ui.components.PurpleBalanceCard
import com.example.ui.theme.LocalFintechColors
import com.example.ui.theme.PastelTileColors
import com.example.ui.theme.TabularMoneyHeroStyle
import com.example.ui.theme.TabularMoneyStyle
import com.example.ui.theme.TabularMonoSmallStyle
import com.example.ui.viewmodel.BoostUpUiState

private val CORE_PLATFORMS = listOf("TikTok", "Instagram", "YouTube", "Facebook", "X", "Telegram")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeDashboardScreen(
    state: BoostUpUiState,
    onOpenOrderFlow: (platform: String, initialMode: Int) -> Unit,
    onOpenWallet: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenAdmin: () -> Unit,
    onSyncAll: () -> Unit,
    onCycleTheme: () -> Unit,
    onSignOut: () -> Unit
) {
    val semantics = LocalFintechColors.current
    val profile = state.profile
    var showAccountSheet by remember { mutableStateOf(false) }

    val initials = remember(profile?.displayName) {
        (profile?.displayName ?: "BG")
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifBlank { "BG" }
    }

    val activeOrdersCount by remember(state.orders) {
        derivedStateOf {
            state.orders.count {
                val st = it.status.lowercase()
                st == "pending" || st == "processing" || st == "in progress" || st == "in_progress"
            }
        }
    }

    val platformCounts by remember(state.services) {
        derivedStateOf {
            CORE_PLATFORMS.map { plat ->
                val count = state.services.count { svc ->
                    val sp = svc.platform.lowercase()
                    when (plat) {
                        "X" -> sp == "x" || "twitter" in sp
                        else -> plat.lowercase() in sp
                    }
                }
                plat to count
            }
        }
    }

    val recentItems by remember(state.orders, state.transactions) {
        derivedStateOf {
            val txEntries = state.transactions.take(5).map { tx ->
                ActivityPreviewItem(
                    id = "tx_${tx.id}",
                    title = tx.type.replaceFirstChar { it.uppercase() } +
                        (tx.depositMethod?.takeIf { it.isNotBlank() }?.let { " • ${it.uppercase()}" } ?: ""),
                    subtitle = tx.createdAt?.take(16)?.replace("T", " ") ?: tx.status,
                    amountText = "${if (tx.isCredit) "+" else "-"}${SecurityValidators.formatGhs(tx.amount)}",
                    isPositive = tx.isCredit,
                    isOrder = false,
                    platform = "Wallet"
                )
            }
            if (txEntries.isNotEmpty()) {
                txEntries
            } else {
                state.orders.take(5).map { ord ->
                    ActivityPreviewItem(
                        id = "ord_${ord.id}",
                        title = ord.displayTitle,
                        subtitle = "${ord.quantity} qty • ${ord.status.replaceFirstChar { it.uppercase() }}",
                        amountText = "-${SecurityValidators.formatGhs(ord.totalCost)}",
                        isPositive = false,
                        isOrder = true,
                        platform = ord.displayPlatform
                    )
                }
            }
        }
    }

    val pagerState = rememberPagerState(pageCount = { 3 })

    PullToRefreshBox(
        isRefreshing = state.isLoadingCatalog || state.isSyncingOrders,
        onRefresh = onSyncAll,
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(top = 12.dp, bottom = 36.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // Row 3 Col 2 Personal Greeting Header (Spotless: Avatar on left, single sleek action circle on right)
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 22.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { showAccountSheet = true }
                                .padding(vertical = 2.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = semantics.pastelViolet.bg,
                                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                                modifier = Modifier.size(46.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = initials,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            Column {
                                Text(
                                    text = "Hey ${profile?.displayName?.substringBefore(" ") ?: "Member"},",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Welcome back",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (state.isAdmin) {
                                Surface(
                                    onClick = onOpenAdmin,
                                    shape = CircleShape,
                                    color = semantics.pastelViolet.bg,
                                    modifier = Modifier
                                        .size(42.dp)
                                        .testTag("home_admin_button")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Outlined.AdminPanelSettings,
                                            contentDescription = "Open Admin Console",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }

                            Surface(
                                onClick = { showAccountSheet = true },
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(0.75.dp, semantics.cardBorder),
                                modifier = Modifier
                                    .size(42.dp)
                                    .shadow(
                                        elevation = 10.dp,
                                        shape = CircleShape,
                                        ambientColor = Color(0x166C4DF6),
                                        spotColor = Color(0x1E6C4DF6)
                                    )
                                    .testTag("home_account_menu_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.Notifications,
                                        contentDescription = "Account & preferences",
                                        tint = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    if (activeOrdersCount > 0) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(top = 9.dp, end = 10.dp)
                                                .size(7.dp)
                                                .clip(CircleShape)
                                                .background(semantics.danger)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Peeking Multi-Card Virtual Wallet Carousel (Exact Row 3 Col 2 composition!)
                item {
                    HorizontalPager(
                        state = pagerState,
                        contentPadding = PaddingValues(horizontal = 22.dp),
                        pageSpacing = 14.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) { page ->
                        when (page) {
                            0 -> {
                                PurpleBalanceCard(
                                    modifier = Modifier
                                        .height(190.dp)
                                        .clickable(onClick = onOpenWallet)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Balance",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Color.White.copy(alpha = 0.85f)
                                        )
                                        Text(
                                            text = "BOOSTUP",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Text(
                                        text = SecurityValidators.formatGhs(profile?.balance ?: 0.0),
                                        style = TabularMoneyHeroStyle,
                                        color = Color.White,
                                        modifier = Modifier.testTag("home_balance_text")
                                    )

                                    Spacer(modifier = Modifier.weight(1f))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = profile?.phoneNumber?.takeIf { it.isNotBlank() }
                                                ?: profile?.email
                                                ?: "Live Wallet",
                                            style = TabularMonoSmallStyle,
                                            color = Color.White.copy(alpha = 0.90f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Surface(
                                            shape = RoundedCornerShape(999.dp),
                                            color = Color.White.copy(alpha = 0.22f)
                                        ) {
                                            Text(
                                                text = "+ Top Up",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            1 -> {
                                PurpleBalanceCard(
                                    gradientColors = listOf(Color(0xFF14B8A6), Color(0xFF10B981), Color(0xFF047857)),
                                    glowColor = Color(0xFF10B981),
                                    showChip = false,
                                    modifier = Modifier
                                        .height(190.dp)
                                        .clickable(onClick = onOpenHistory)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Active Orders",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Color.White.copy(alpha = 0.88f)
                                        )
                                        Text(
                                            text = "LIVE SYNC",
                                            style = TabularMonoSmallStyle,
                                            color = Color.White
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "$activeOrdersCount Running",
                                        style = TabularMoneyHeroStyle,
                                        color = Color.White
                                    )
                                    Spacer(modifier = Modifier.weight(1f))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${state.orders.size} total orders placed",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White.copy(alpha = 0.90f)
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(999.dp),
                                            color = Color.White.copy(alpha = 0.22f)
                                        ) {
                                            Text(
                                                text = "Track →",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            else -> {
                                PurpleBalanceCard(
                                    gradientColors = listOf(Color(0xFFFB7185), Color(0xFFEC4899), Color(0xFFBE185D)),
                                    glowColor = Color(0xFFEC4899),
                                    showChip = false,
                                    modifier = Modifier
                                        .height(190.dp)
                                        .clickable { onOpenOrderFlow("All", 1) }
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Promo Bundles",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Color.White.copy(alpha = 0.88f)
                                        )
                                        Text(
                                            text = "HOT DEALS",
                                            style = TabularMonoSmallStyle,
                                            color = Color.White
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "${state.promoPackages.size.coerceAtLeast(state.services.size)} Plans",
                                        style = TabularMoneyHeroStyle,
                                        color = Color.White
                                    )
                                    Spacer(modifier = Modifier.weight(1f))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Instant Ghana SMM delivery",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White.copy(alpha = 0.90f)
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(999.dp),
                                            color = Color.White.copy(alpha = 0.22f)
                                        ) {
                                            Text(
                                                text = "Order →",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (state.catalogError != null) {
                    item {
                        Box(modifier = Modifier.padding(horizontal = 22.dp)) {
                            ErrorBanner(message = state.catalogError, onRetry = onSyncAll)
                        }
                    }
                }

                // Operations Row (Pure-white elevated floating tiles matching Row 3 Col 2)
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 22.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        SectionHeadingWithArrow(
                            title = "Operations",
                            onClick = { onOpenOrderFlow("All", 0) }
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            OperationPastelTile(
                                label = "New Order",
                                icon = Icons.Rounded.Bolt,
                                colors = semantics.pastelViolet,
                                onClick = { onOpenOrderFlow("All", 0) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("op_new_order")
                            )
                            OperationPastelTile(
                                label = "Mass Order",
                                icon = Icons.Rounded.Layers,
                                colors = semantics.pastelMint,
                                onClick = { onOpenOrderFlow("All", 2) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("op_mass_order")
                            )
                            OperationPastelTile(
                                label = "Top Up",
                                icon = Icons.Rounded.AccountBalanceWallet,
                                colors = semantics.pastelPeach,
                                onClick = onOpenWallet,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("op_top_up")
                            )
                            OperationPastelTile(
                                label = "Sync",
                                icon = Icons.Rounded.Sync,
                                colors = semantics.pastelSky,
                                onClick = onSyncAll,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("op_sync")
                            )
                        }
                    }
                }

                // Social Platforms 3x2 Floating White Cards with Authentic Custom Brand Vector Icons
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 22.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        SectionHeadingWithArrow(
                            title = "Platforms",
                            onClick = { onOpenOrderFlow("All", 0) }
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            platformCounts.chunked(3).forEach { rowItems ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    rowItems.forEach { (platform, count) ->
                                        FloatingWhiteCard(
                                            onClick = { onOpenOrderFlow(platform, 0) },
                                            cornerRadius = 18.dp,
                                            shadowDp = 12.dp,
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("platform_tile_${platform.lowercase()}")
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 16.dp, horizontal = 8.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                PlatformIconBadge(
                                                    platform = platform,
                                                    size = 46.dp,
                                                    cornerRadius = 14.dp
                                                )
                                                Spacer(modifier = Modifier.height(9.dp))
                                                Text(
                                                    text = platform,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 1
                                                )
                                                Text(
                                                    text = if (count > 0) "$count plans" else "Browse",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Featured Promo Bundles Strip (when live promos exist)
                if (state.promoPackages.isNotEmpty()) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Box(modifier = Modifier.padding(horizontal = 22.dp)) {
                                SectionHeadingWithArrow(
                                    title = "Promo Bundles",
                                    onClick = { onOpenOrderFlow("All", 1) }
                                )
                            }
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 22.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(state.promoPackages.take(6), key = { it.id }) { promo ->
                                    FloatingWhiteCard(
                                        onClick = { onOpenOrderFlow("All", 1) },
                                        cornerRadius = 18.dp,
                                        shadowDp = 12.dp,
                                        modifier = Modifier.width(216.dp)
                                    ) {
                                        Column(modifier = Modifier.padding(16.dp)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.LocalOffer,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(15.dp)
                                                )
                                                Text(
                                                    text = promo.platform ?: "PROMO",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = promo.name,
                                                style = MaterialTheme.typography.titleSmall,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Spacer(modifier = Modifier.height(10.dp))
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
                    }
                }

                // Recent Transactions / Activity (Exact Row 3 Col 2 clean rows + amount pills)
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 22.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SectionHeadingWithArrow(
                            title = "Transactions",
                            onClick = if (state.transactions.isNotEmpty()) onOpenWallet else onOpenHistory
                        )
                        if (recentItems.isEmpty()) {
                            FloatingWhiteCard(
                                cornerRadius = 18.dp,
                                shadowDp = 10.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Your recent orders and wallet deposits will appear here.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(18.dp)
                                )
                            }
                        } else {
                            FloatingWhiteCard(
                                cornerRadius = 20.dp,
                                shadowDp = 12.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 6.dp)
                                ) {
                                    recentItems.forEachIndexed { idx, item ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(14.dp))
                                                .clickable {
                                                    if (item.isOrder) onOpenHistory() else onOpenWallet()
                                                }
                                                .padding(vertical = 11.dp, horizontal = 2.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            if (item.isOrder) {
                                                PlatformIconBadge(
                                                    platform = item.platform,
                                                    size = 44.dp,
                                                    cornerRadius = 14.dp
                                                )
                                            } else {
                                                PastelIconBox(
                                                    icon = if (item.isPositive) Icons.Rounded.ArrowDownward else Icons.Rounded.ArrowUpward,
                                                    colors = if (item.isPositive) semantics.pastelMint else semantics.pastelRose,
                                                    size = 44.dp,
                                                    cornerRadius = 14.dp,
                                                    contentDescription = item.title
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = item.title,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = item.subtitle,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(8.dp))
                                            AmountPill(
                                                text = item.amountText,
                                                isPositive = item.isPositive
                                            )
                                        }
                                        if (idx < recentItems.lastIndex) {
                                            HorizontalDivider(
                                                color = semantics.divider,
                                                thickness = 0.75.dp
                                            )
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

    // Sleek Account & Preferences Bottom Sheet (replaces cluttered header icon buttons)
    if (showAccountSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAccountSheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.padding(bottom = 8.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = semantics.pastelViolet.bg,
                        modifier = Modifier.size(52.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = initials,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = profile?.displayName ?: "BoostUp Member",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = listOfNotNull(profile?.phoneNumber, profile?.email).joinToString(" • "),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                HorizontalDivider(color = semantics.divider)

                val (themeIcon, themeSubtitle) = when (state.session.themeMode) {
                    ThemeMode.LIGHT -> Icons.Outlined.LightMode to "Currently Light"
                    ThemeMode.DARK -> Icons.Outlined.DarkMode to "Currently Dark"
                    ThemeMode.SYSTEM -> Icons.Outlined.SettingsBrightness to "Following System"
                }

                AccountSheetActionRow(
                    icon = themeIcon,
                    colors = semantics.pastelViolet,
                    title = "Appearance",
                    subtitle = "$themeSubtitle — tap to switch",
                    onClick = onCycleTheme,
                    testTag = "theme_toggle_button"
                )

                AccountSheetActionRow(
                    icon = Icons.Rounded.Sync,
                    colors = semantics.pastelSky,
                    title = "Sync Live Data",
                    subtitle = "Refresh balance, orders, and services",
                    onClick = {
                        showAccountSheet = false
                        onSyncAll()
                    }
                )

                if (state.isAdmin) {
                    AccountSheetActionRow(
                        icon = Icons.Outlined.AdminPanelSettings,
                        colors = semantics.pastelMint,
                        title = "Admin Console",
                        subtitle = "Manage orders, deposits, services & users",
                        onClick = {
                            showAccountSheet = false
                            onOpenAdmin()
                        }
                    )
                }

                AccountSheetActionRow(
                    icon = Icons.AutoMirrored.Outlined.Logout,
                    colors = semantics.pastelRose,
                    title = "Sign Out",
                    subtitle = "Disconnect this device from BoostUp GH",
                    onClick = {
                        showAccountSheet = false
                        onSignOut()
                    },
                    testTag = "sign_out_button"
                )
            }
        }
    }
}

@Composable
private fun AccountSheetActionRow(
    icon: ImageVector,
    colors: PastelTileColors,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 4.dp)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PastelIconBox(icon = icon, colors = colors, size = 42.dp, cornerRadius = 13.dp)
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private data class ActivityPreviewItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val amountText: String,
    val isPositive: Boolean,
    val isOrder: Boolean,
    val platform: String
)

@Composable
private fun SectionHeadingWithArrow(
    title: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Icon(
            imageVector = Icons.Rounded.PlayArrow,
            contentDescription = "See all $title",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(16.dp)
        )
    }
}
