package com.example.ui.screens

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.AdminPanelSettings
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.network.SecurityValidators
import com.example.ui.components.AmountPill
import com.example.ui.components.ErrorBanner
import com.example.ui.components.OperationPastelTile
import com.example.ui.components.PastelIconBox
import com.example.ui.components.PurpleBalanceCard
import com.example.ui.components.ThemeCycleButton
import com.example.ui.components.platformVisuals
import com.example.ui.theme.LocalFintechColors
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
    val initials = remember(profile?.displayName) {
        (profile?.displayName ?: "BG")
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifBlank { "BG" }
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
            val txEntries = state.transactions.take(4).map { tx ->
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
                state.orders.take(4).map { ord ->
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
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 110.dp),
                verticalArrangement = Arrangement.spacedBy(22.dp)
            ) {
                // Row 3 Col 2 Style Personal Greeting Header (Zero heavy TopAppBar!)
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(semantics.pastelViolet.bg),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = initials,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Column {
                                Text(
                                    text = "Hey ${profile?.displayName ?: "Member"},",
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

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (state.isAdmin) {
                                Surface(
                                    onClick = onOpenAdmin,
                                    shape = CircleShape,
                                    color = semantics.pastelViolet.bg,
                                    modifier = Modifier
                                        .size(40.dp)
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
                            ThemeCycleButton(
                                themeMode = state.session.themeMode,
                                onCycleTheme = onCycleTheme
                            )
                            Surface(
                                onClick = onSignOut,
                                shape = CircleShape,
                                color = semantics.subtleSurface,
                                modifier = Modifier
                                    .size(40.dp)
                                    .testTag("sign_out_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Outlined.Logout,
                                        contentDescription = "Sign out",
                                        tint = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Signature Vibrant Purple Gradient Balance Card (Row 3 Col 2)
                item {
                    PurpleBalanceCard(
                        modifier = Modifier.clickable(onClick = onOpenWallet)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Balance",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.82f)
                            )
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = Color.White.copy(alpha = 0.18f)
                            ) {
                                Text(
                                    text = "BOOSTUP GH",
                                    style = TabularMonoSmallStyle,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = SecurityValidators.formatGhs(profile?.balance ?: 0.0),
                            style = TabularMoneyHeroStyle,
                            color = Color.White,
                            modifier = Modifier.testTag("home_balance_text")
                        )

                        Spacer(modifier = Modifier.height(22.dp))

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
                                color = Color.White.copy(alpha = 0.85f)
                            )
                            Text(
                                text = "${state.services.size} Services",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                    }
                }

                if (state.catalogError != null) {
                    item {
                        ErrorBanner(message = state.catalogError, onRetry = onSyncAll)
                    }
                }

                // Operations Row (Exact Row 3 Col 2 rhythm!)
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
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

                // Social Platforms 3x2 Pastel Grid (Row 4 Col 2 Bill Pay aesthetic!)
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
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
                                        val (icon, pastel) = platformVisuals(platform)
                                        Surface(
                                            onClick = { onOpenOrderFlow(platform, 0) },
                                            shape = RoundedCornerShape(18.dp),
                                            color = semantics.subtleSurface,
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("platform_tile_${platform.lowercase()}")
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 14.dp, horizontal = 8.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                PastelIconBox(
                                                    icon = icon,
                                                    colors = pastel,
                                                    size = 44.dp,
                                                    cornerRadius = 14.dp,
                                                    contentDescription = platform
                                                )
                                                Spacer(modifier = Modifier.height(8.dp))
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
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            SectionHeadingWithArrow(
                                title = "Promo Bundles",
                                onClick = { onOpenOrderFlow("All", 1) }
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                items(state.promoPackages.take(6), key = { it.id }) { promo ->
                                    Surface(
                                        onClick = { onOpenOrderFlow("All", 1) },
                                        shape = RoundedCornerShape(18.dp),
                                        color = semantics.pastelViolet.bg,
                                        modifier = Modifier.width(210.dp)
                                    ) {
                                        Column(modifier = Modifier.padding(14.dp)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.LocalOffer,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(16.dp)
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
                                            Spacer(modifier = Modifier.height(8.dp))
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

                // Recent Transactions / Activity (Exact Row 3 Col 2 clean rows + amount pills!)
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionHeadingWithArrow(
                            title = "Transactions",
                            onClick = if (state.transactions.isNotEmpty()) onOpenWallet else onOpenHistory
                        )
                        if (recentItems.isEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = semantics.subtleSurface,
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
                            Column(modifier = Modifier.fillMaxWidth()) {
                                recentItems.forEachIndexed { idx, item ->
                                    val (icon, pastel) = if (item.isOrder) {
                                        platformVisuals(item.platform)
                                    } else if (item.isPositive) {
                                        Icons.Rounded.ArrowDownward to semantics.pastelMint
                                    } else {
                                        Icons.Rounded.ArrowUpward to semantics.pastelRose
                                    }
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .clickable {
                                                if (item.isOrder) onOpenHistory() else onOpenWallet()
                                            }
                                            .padding(vertical = 10.dp, horizontal = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        PastelIconBox(
                                            icon = icon,
                                            colors = pastel,
                                            size = 44.dp,
                                            cornerRadius = 14.dp,
                                            contentDescription = item.title
                                        )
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
                                            color = semantics.cardBorder,
                                            thickness = 0.7.dp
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
