package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.SettingsBrightness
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.ThemeMode
import com.example.data.network.SecurityValidators
import com.example.ui.components.CustomMenu3DIcon
import com.example.ui.components.CustomPlatform3DIcon
import com.example.ui.components.ErrorBanner
import com.example.ui.components.PurpleBalanceCard
import com.example.ui.theme.LocalFintechColors
import com.example.ui.theme.TabularMoneyHeroStyle
import com.example.ui.theme.TabularMoneyStyle
import com.example.ui.theme.tactilePress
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
                    svc.platform.contains(plat, ignoreCase = true) ||
                        svc.name.contains(plat, ignoreCase = true)
                }
                plat to count
            }
        }
    }

    val recentOrders = remember(state.orders) { state.orders.take(4) }

    PullToRefreshBox(
        isRefreshing = state.isLoadingWallet || state.isLoadingOrders,
        onRefresh = onSyncAll,
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 560.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // 1. Greeting Header + Initials Avatar
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Welcome back",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = profile?.displayName?.ifBlank { "BoostUp Member" } ?: "BoostUp Member",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        val menuInteraction = remember { MutableInteractionSource() }
                        Box(
                            modifier = Modifier
                                .tactilePress(menuInteraction, pressedScale = 0.94f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(
                                    interactionSource = menuInteraction,
                                    indication = null,
                                    onClick = { showAccountSheet = !showAccountSheet }
                                )
                                .testTag("home_account_menu_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            CustomMenu3DIcon(
                                isOpen = showAccountSheet,
                                size = 38.dp
                            )
                        }
                    }
                }

                val homeError = state.walletError ?: state.ordersError
                if (homeError != null) {
                    item {
                        ErrorBanner(message = homeError, onRetry = onSyncAll)
                    }
                }

                // 2. Forest Emerald Ledger Balance Hero Card
                item {
                    PurpleBalanceCard(showChip = false) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Available Balance",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.82f)
                            )
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = Color.White.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = "$activeOrdersCount Active Orders",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = SecurityValidators.formatGhs(profile?.balance ?: 0.0),
                            style = TabularMoneyHeroStyle,
                            color = Color.White
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            val topUpInteraction = remember { MutableInteractionSource() }
                            Surface(
                                onClick = onOpenWallet,
                                interactionSource = topUpInteraction,
                                shape = RoundedCornerShape(12.dp),
                                color = Color.White,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp)
                                    .tactilePress(topUpInteraction)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "+ Top Up",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF0D5C46)
                                    )
                                }
                            }

                            val boostInteraction = remember { MutableInteractionSource() }
                            Surface(
                                onClick = { onOpenOrderFlow("All", 0) },
                                interactionSource = boostInteraction,
                                shape = RoundedCornerShape(12.dp),
                                color = Color.White.copy(alpha = 0.16f),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp)
                                    .tactilePress(boostInteraction)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "New Boost",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }

                // 3. Quick Boost 3x2 Platform Grid
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Quick Boost",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "${CORE_PLATFORMS.size} Platforms",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        platformCounts.chunked(3).forEach { rowPlatforms ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowPlatforms.forEach { (platform, count) ->
                                    val interaction = remember { MutableInteractionSource() }
                                    Surface(
                                        onClick = { onOpenOrderFlow(platform, 0) },
                                        interactionSource = interaction,
                                        shape = RoundedCornerShape(14.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(1.dp, semantics.cardBorder),
                                        modifier = Modifier
                                            .weight(1f)
                                            .tactilePress(interaction, pressedScale = 0.96f)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            CustomPlatform3DIcon(
                                                platform = platform,
                                                size = 34.dp
                                            )
                                            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                                Text(
                                                    text = platform,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "$count services",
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

                // 4. Recent Activity Ledger Card
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Recent Activity",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "View all",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable(onClick = onOpenHistory)
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, semantics.cardBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (recentOrders.isEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(20.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "No recent orders yet. Tap New Boost to start.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            } else {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    recentOrders.forEachIndexed { idx, order ->
                                        val isCompleted = order.status.equals("completed", true)
                                        val pillBg = if (isCompleted) semantics.successContainer else semantics.warningContainer
                                        val pillFg = if (isCompleted) semantics.success else semantics.warning

                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable(onClick = onOpenHistory)
                                                .padding(horizontal = 14.dp, vertical = 12.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .padding(end = 10.dp),
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Text(
                                                    text = order.displayTitle,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Surface(
                                                    shape = RoundedCornerShape(999.dp),
                                                    color = pillBg
                                                ) {
                                                    Text(
                                                        text = order.status.replaceFirstChar { it.uppercase() },
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = pillFg,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                            Text(
                                                text = SecurityValidators.formatGhs(order.totalCost),
                                                style = TabularMoneyStyle,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                        if (idx < recentOrders.lastIndex) {
                                            HorizontalDivider(color = semantics.divider, thickness = 1.dp)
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

    if (showAccountSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAccountSheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = profile?.displayName ?: "Account",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                if (!profile?.email.isNullOrBlank()) {
                    Text(
                        text = profile?.email.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                HorizontalDivider(color = semantics.divider)

                val themeIcon = when (state.session.themeMode) {
                    ThemeMode.LIGHT -> Icons.Outlined.LightMode
                    ThemeMode.DARK -> Icons.Outlined.DarkMode
                    ThemeMode.SYSTEM -> Icons.Outlined.SettingsBrightness
                }
                AccountSheetRow(
                    icon = themeIcon,
                    label = "Theme: ${state.session.themeMode.name.lowercase().replaceFirstChar { it.uppercase() }}",
                    onClick = onCycleTheme
                )
                AccountSheetRow(
                    icon = Icons.Rounded.Sync,
                    label = "Sync Balance & Orders",
                    onClick = {
                        onSyncAll()
                        showAccountSheet = false
                    }
                )
                if (state.isAdmin) {
                    AccountSheetRow(
                        icon = Icons.Outlined.AdminPanelSettings,
                        label = "Admin Console",
                        onClick = {
                            showAccountSheet = false
                            onOpenAdmin()
                        }
                    )
                }
                AccountSheetRow(
                    icon = Icons.AutoMirrored.Outlined.Logout,
                    label = "Sign Out",
                    tint = semantics.danger,
                    onClick = {
                        showAccountSheet = false
                        onSignOut()
                    }
                )
            }
        }
    }
}

@Composable
private fun AccountSheetRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = tint
        )
    }
}
