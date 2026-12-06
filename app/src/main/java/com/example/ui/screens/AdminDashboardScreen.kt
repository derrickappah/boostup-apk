package com.example.ui.screens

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.SmmService
import com.example.data.model.TransactionRecord
import com.example.data.model.UserProfile
import com.example.data.network.SecurityValidators
import com.example.ui.components.AmountPill
import com.example.ui.components.DonutSegment
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorBanner
import com.example.ui.components.LoopDonutChart
import com.example.ui.components.LoopInputField
import com.example.ui.components.LoopPrimaryButton
import com.example.ui.components.PastelIconBox
import com.example.ui.components.PlatformTag
import com.example.ui.components.PresetPill
import com.example.ui.components.StatusPill
import com.example.ui.components.platformVisuals
import com.example.ui.theme.LocalFintechColors
import com.example.ui.theme.PastelTileColors
import com.example.ui.theme.TabularMoneyStyle
import com.example.ui.theme.TabularMonoSmallStyle
import com.example.ui.viewmodel.BoostUpUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    state: BoostUpUiState,
    onBackToHome: () -> Unit,
    onLoadAdmin: (Int?) -> Unit,
    onRetryOrder: (String) -> Unit,
    onCancelOrder: (String) -> Unit,
    onApproveDeposit: (TransactionRecord) -> Unit,
    onRejectDeposit: (String) -> Unit,
    onUpdateService: (String, Boolean, Double, Int, Int) -> Unit,
    onSearchUsers: (String) -> Unit,
    onAdjustUserBalance: (String, String, Double, String) -> Unit
) {
    var sectionIndex by rememberSaveable { mutableIntStateOf(0) } // 0=Overview, 1=Orders, 2=Deposits, 3=Services, 4=Users
    var userSearch by rememberSaveable { mutableStateOf("") }
    var editingService by remember { mutableStateOf<SmmService?>(null) }
    var adjustingUser by remember { mutableStateOf<UserProfile?>(null) }

    val semantics = LocalFintechColors.current
    val sections = listOf(
        "Overview",
        "Orders (${state.adminOrders.size})",
        "Deposits (${state.pendingDeposits.size})",
        "Services (${state.adminServices.size})",
        "Users (${state.adminUsers.size})"
    )

    PullToRefreshBox(
        isRefreshing = state.isLoadingAdmin,
        onRefresh = { onLoadAdmin(state.adminDaysFilter) },
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Editorial header with back arrow + refresh circle
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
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
                            Column {
                                Text(
                                    text = "Admin Console",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Live BoostUp GH Operations",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Surface(
                            onClick = { onLoadAdmin(state.adminDaysFilter) },
                            shape = CircleShape,
                            color = semantics.subtleSurface,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = "Refresh admin",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }
                }

                // Section pill tabs
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(sections.size) { index ->
                            PresetPill(
                                label = sections[index],
                                selected = sectionIndex == index,
                                onClick = { sectionIndex = index },
                                modifier = Modifier.testTag("admin_tab_$index")
                            )
                        }
                    }
                }

                if (state.adminError != null) {
                    item {
                        ErrorBanner(
                            message = state.adminError,
                            onRetry = { onLoadAdmin(state.adminDaysFilter) }
                        )
                    }
                }

                when (sectionIndex) {
                    0 -> {
                        // Date range selector pills
                        item {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                val ranges = listOf(1 to "24h", 7 to "7 Days", 30 to "30 Days", null to "All Time")
                                items(ranges) { (days, label) ->
                                    PresetPill(
                                        label = label,
                                        selected = state.adminDaysFilter == days,
                                        onClick = { onLoadAdmin(days) }
                                    )
                                }
                            }
                        }

                        // Donut Chart + 3 Pastel Summary Tiles (Row 5 Col 4 of Design Sheet)
                        item {
                            val stats = state.adminStats
                            val completedEstimate = (stats.totalOrders - stats.pendingOrders).coerceAtLeast(0)
                            val inProgressCount = state.adminOrders.count {
                                it.status.equals("in progress", ignoreCase = true) ||
                                    it.status.equals("processing", ignoreCase = true)
                            }
                            val completedCount = (completedEstimate - inProgressCount).coerceAtLeast(0)
                            val segments = if (stats.totalOrders > 0) {
                                listOf(
                                    DonutSegment(completedCount.toFloat().coerceAtLeast(0.5f), semantics.success),
                                    DonutSegment(inProgressCount.toFloat().coerceAtLeast(0f), MaterialTheme.colorScheme.primary),
                                    DonutSegment(stats.pendingOrders.toFloat().coerceAtLeast(0f), semantics.warning)
                                )
                            } else {
                                listOf(
                                    DonutSegment(1f, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                                )
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                LoopDonutChart(
                                    centerValue = stats.totalOrders.toString(),
                                    centerLabel = "Total Orders",
                                    segments = segments
                                )

                                Spacer(modifier = Modifier.height(14.dp))

                                // Subtle legend row
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    DonutLegendDot(color = semantics.success, label = "Fulfilled")
                                    DonutLegendDot(color = MaterialTheme.colorScheme.primary, label = "Active")
                                    DonutLegendDot(color = semantics.warning, label = "Pending")
                                }

                                Spacer(modifier = Modifier.height(22.dp))

                                // 3 Pastel KPI Summary Tiles matching Row 5 Col 4
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    PastelStatTile(
                                        value = SecurityValidators.formatGhs(stats.totalRevenue),
                                        label = "Revenue",
                                        colors = semantics.pastelViolet,
                                        modifier = Modifier.weight(1f)
                                    )
                                    PastelStatTile(
                                        value = stats.pendingOrders.toString(),
                                        label = "Pending",
                                        colors = semantics.pastelPeach,
                                        modifier = Modifier.weight(1f)
                                    )
                                    PastelStatTile(
                                        value = SecurityValidators.formatGhs(stats.totalDeposits),
                                        label = "Deposits",
                                        colors = semantics.pastelMint,
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                // Secondary 2-column operational counts
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    PastelStatTile(
                                        value = stats.totalUsers.toString(),
                                        label = "Total Users",
                                        colors = semantics.pastelSky,
                                        modifier = Modifier.weight(1f)
                                    )
                                    PastelStatTile(
                                        value = state.pendingDeposits.size.toString(),
                                        label = "Pending Deposits",
                                        colors = semantics.pastelRose,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }

                    1 -> {
                        // Orders Management
                        if (state.adminOrders.isEmpty()) {
                            item {
                                EmptyStateCard(
                                    icon = Icons.Outlined.ReceiptLong,
                                    title = "No Panel Orders Loaded",
                                    description = "Refresh to pull the latest orders from BoostUp GH."
                                )
                            }
                        }
                        items(state.adminOrders, key = { it.id }) { order ->
                            val (icon, pastel) = platformVisuals(order.displayPlatform)
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    PastelIconBox(
                                        icon = icon,
                                        colors = pastel,
                                        size = 44.dp,
                                        cornerRadius = 14.dp
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = order.displayTitle,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "#${order.id.take(8)} • ${order.profiles?.name ?: order.profiles?.email ?: "Customer"} • ${order.quantity} qty",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = SecurityValidators.formatGhs(order.totalCost),
                                            style = TabularMoneyStyle,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        StatusPill(status = order.status)
                                    }
                                }

                                Row(
                                    modifier = Modifier.padding(start = 56.dp, bottom = 10.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        onClick = { onRetryOrder(order.id) },
                                        shape = RoundedCornerShape(999.dp),
                                        color = semantics.pastelViolet.bg
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Replay,
                                                contentDescription = null,
                                                tint = semantics.pastelViolet.fg,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = "Retry",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = semantics.pastelViolet.fg
                                            )
                                        }
                                    }
                                    if (order.canCancel) {
                                        Surface(
                                            onClick = { onCancelOrder(order.id) },
                                            shape = RoundedCornerShape(999.dp),
                                            color = semantics.dangerContainer
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Close,
                                                    contentDescription = null,
                                                    tint = semantics.danger,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Text(
                                                    text = "Cancel",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = semantics.danger
                                                )
                                            }
                                        }
                                    }
                                }
                                HorizontalDivider(color = semantics.divider)
                            }
                        }
                    }

                    2 -> {
                        // Pending Deposits Queue
                        if (state.pendingDeposits.isEmpty()) {
                            item {
                                EmptyStateCard(
                                    icon = Icons.Outlined.AccountBalanceWallet,
                                    title = "No Pending Deposits",
                                    description = "All deposit transactions have been processed."
                                )
                            }
                        }
                        items(state.pendingDeposits, key = { it.id }) { tx ->
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    PastelIconBox(
                                        icon = Icons.Outlined.AccountBalanceWallet,
                                        colors = semantics.pastelMint,
                                        size = 44.dp,
                                        cornerRadius = 14.dp
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = tx.profiles?.name ?: tx.profiles?.email ?: "User",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${tx.depositMethod?.uppercase() ?: "DEPOSIT"} • Ref ${tx.referenceCode}",
                                            style = TabularMonoSmallStyle,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    AmountPill(
                                        text = "+${SecurityValidators.formatGhs(tx.amount)}",
                                        isPositive = true
                                    )
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 56.dp, bottom = 10.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        onClick = { onApproveDeposit(tx) },
                                        shape = RoundedCornerShape(999.dp),
                                        color = semantics.success,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(vertical = 9.dp),
                                            horizontalArrangement = Arrangement.Center,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.CheckCircle,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "Approve",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = Color.White
                                            )
                                        }
                                    }
                                    Surface(
                                        onClick = { onRejectDeposit(tx.id) },
                                        shape = RoundedCornerShape(999.dp),
                                        color = semantics.dangerContainer,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(vertical = 9.dp),
                                            horizontalArrangement = Arrangement.Center,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = null,
                                                tint = semantics.danger,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "Reject",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = semantics.danger
                                            )
                                        }
                                    }
                                }
                                HorizontalDivider(color = semantics.divider)
                            }
                        }
                    }

                    3 -> {
                        // Services Management
                        if (state.adminServices.isEmpty()) {
                            item {
                                EmptyStateCard(
                                    icon = Icons.Outlined.Inventory2,
                                    title = "No Services Loaded",
                                    description = "Refresh to fetch services from BoostUp GH."
                                )
                            }
                        }
                        items(state.adminServices, key = { it.id }) { svc ->
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        PlatformTag(platform = svc.platform)
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = svc.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "${SecurityValidators.formatRate(svc)} • Min ${svc.minQuantity} • Max ${svc.maxQuantity}",
                                            style = TabularMonoSmallStyle,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    IconButton(onClick = { editingService = svc }) {
                                        Icon(
                                            imageVector = Icons.Outlined.Edit,
                                            contentDescription = "Edit service",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Switch(
                                        checked = svc.enabled,
                                        onCheckedChange = { next ->
                                            onUpdateService(svc.id, next, svc.rate, svc.minQuantity, svc.maxQuantity)
                                        }
                                    )
                                }
                                HorizontalDivider(color = semantics.divider)
                            }
                        }
                    }

                    4 -> {
                        // Users Directory & Balance Adjustments
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                LoopInputField(
                                    label = "",
                                    value = userSearch,
                                    onValueChange = { userSearch = it },
                                    placeholder = "Search name, email, or phone...",
                                    leadingIcon = Icons.Outlined.Search,
                                    modifier = Modifier.weight(1f)
                                )
                                Surface(
                                    onClick = { onSearchUsers(userSearch) },
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.height(52.dp)
                                ) {
                                    Box(
                                        modifier = Modifier.padding(horizontal = 18.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "Find",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }

                        if (state.adminUsers.isEmpty()) {
                            item {
                                EmptyStateCard(
                                    icon = Icons.Outlined.People,
                                    title = "No Users Found",
                                    description = "Search by name, email, or phone number."
                                )
                            }
                        }
                        items(state.adminUsers, key = { it.id }) { usr ->
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    PastelIconBox(
                                        icon = Icons.Outlined.People,
                                        colors = semantics.pastelViolet,
                                        size = 44.dp,
                                        cornerRadius = 14.dp
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = usr.displayName,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f, fill = false)
                                            )
                                            StatusPill(status = usr.role)
                                        }
                                        Text(
                                            text = listOfNotNull(usr.email, usr.phoneNumber).joinToString(" • "),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = SecurityValidators.formatGhs(usr.balance),
                                            style = TabularMoneyStyle,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Surface(
                                            onClick = { adjustingUser = usr },
                                            shape = RoundedCornerShape(999.dp),
                                            color = semantics.pastelViolet.bg
                                        ) {
                                            Text(
                                                text = "Adjust",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = semantics.pastelViolet.fg,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                                HorizontalDivider(color = semantics.divider)
                            }
                        }
                    }
                }
            }
        }
    }

    // Edit Service Dialog
    editingService?.let { svc ->
        var rateInput by remember(svc.id) { mutableStateOf(svc.rate.toString()) }
        var minInput by remember(svc.id) { mutableStateOf(svc.minQuantity.toString()) }
        var maxInput by remember(svc.id) { mutableStateOf(svc.maxQuantity.toString()) }
        var enabledState by remember(svc.id) { mutableStateOf(svc.enabled) }

        AlertDialog(
            onDismissRequest = { editingService = null },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(24.dp),
            title = { Text("Edit Service", style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = svc.name,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LoopInputField(
                        label = "Rate (GH₵)",
                        value = rateInput,
                        onValueChange = { rateInput = it.filter { c -> c.isDigit() || c == '.' } },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                    LoopInputField(
                        label = "Min Quantity",
                        value = minInput,
                        onValueChange = { minInput = it.filter { c -> c.isDigit() } },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    LoopInputField(
                        label = "Max Quantity",
                        value = maxInput,
                        onValueChange = { maxInput = it.filter { c -> c.isDigit() } },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Active / Visible", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = enabledState, onCheckedChange = { enabledState = it })
                    }
                }
            },
            confirmButton = {
                LoopPrimaryButton(
                    text = "Save Changes",
                    onClick = {
                        val r = rateInput.toDoubleOrNull() ?: svc.rate
                        val mn = minInput.toIntOrNull() ?: svc.minQuantity
                        val mx = maxInput.toIntOrNull() ?: svc.maxQuantity
                        onUpdateService(svc.id, enabledState, r, mn, mx)
                        editingService = null
                    },
                    modifier = Modifier.width(148.dp)
                )
            },
            dismissButton = {
                TextButton(onClick = { editingService = null }) { Text("Cancel") }
            }
        )
    }

    // Adjust User Balance Dialog
    adjustingUser?.let { usr ->
        var action by remember(usr.id) { mutableStateOf("add") }
        var amountInput by remember(usr.id) { mutableStateOf("") }
        var reasonInput by remember(usr.id) { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { adjustingUser = null },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(24.dp),
            title = { Text("Adjust Balance", style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "${usr.displayName} • Current ${SecurityValidators.formatGhs(usr.balance)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PresetPill(
                            label = "Credit (+)",
                            selected = action == "add",
                            onClick = { action = "add" }
                        )
                        PresetPill(
                            label = "Debit (-)",
                            selected = action == "subtract",
                            onClick = { action = "subtract" }
                        )
                    }
                    LoopInputField(
                        label = "Amount (GH₵)",
                        value = amountInput,
                        onValueChange = { amountInput = it.filter { c -> c.isDigit() || c == '.' } },
                        placeholder = "0.00",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                    LoopInputField(
                        label = "Audit Reason",
                        value = reasonInput,
                        onValueChange = { reasonInput = it },
                        placeholder = "Manual adjustment reason"
                    )
                }
            },
            confirmButton = {
                LoopPrimaryButton(
                    text = "Apply",
                    enabled = (amountInput.toDoubleOrNull() ?: 0.0) > 0.0,
                    onClick = {
                        val amt = amountInput.toDoubleOrNull() ?: 0.0
                        if (amt > 0.0) {
                            onAdjustUserBalance(usr.id, action, amt, reasonInput)
                            adjustingUser = null
                        }
                    },
                    modifier = Modifier.width(120.dp)
                )
            },
            dismissButton = {
                TextButton(onClick = { adjustingUser = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun PastelStatTile(
    value: String,
    label: String,
    colors: PastelTileColors,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = colors.bg
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = TabularMoneyStyle,
                fontWeight = FontWeight.Bold,
                color = colors.fg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun DonutLegendDot(
    color: Color,
    label: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(color, CircleShape)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
