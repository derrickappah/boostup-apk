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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Autorenew
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.OrderRecord
import com.example.data.network.SecurityValidators
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorBanner
import com.example.ui.components.LoopInputField
import com.example.ui.components.PlatformIconBadge
import com.example.ui.components.PresetPill
import com.example.ui.components.StatusPill
import com.example.ui.theme.LocalFintechColors
import com.example.ui.theme.TabularMoneyStyle
import com.example.ui.theme.TabularMonoSmallStyle
import com.example.ui.viewmodel.BoostUpUiState

private val ORDER_STATUS_FILTERS = listOf(
    "All", "Pending", "In Progress", "Processing", "Completed", "Partial", "Canceled"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrdersHistoryScreen(
    state: BoostUpUiState,
    onRefreshOrders: (Boolean) -> Unit,
    onCancelOrder: (String) -> Unit,
    onRequestRefill: (OrderRecord) -> Unit,
    onNavigateToOrder: () -> Unit
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedStatus by rememberSaveable { mutableStateOf("All") }
    var selectedOrder by remember { mutableStateOf<OrderRecord?>(null) }

    val clipboard = LocalClipboardManager.current
    val semantics = LocalFintechColors.current

    val filteredOrders by remember(state.orders, searchQuery, selectedStatus) {
        derivedStateOf {
            state.orders.filter { order ->
                val matchesStatus = selectedStatus == "All" ||
                    order.status.equals(selectedStatus, ignoreCase = true) ||
                    (selectedStatus == "Canceled" && order.status.equals("cancelled", ignoreCase = true))
                val q = searchQuery.trim()
                val matchesQuery = q.isEmpty() ||
                    order.id.contains(q, ignoreCase = true) ||
                    order.displayTitle.contains(q, ignoreCase = true) ||
                    order.link.contains(q, ignoreCase = true)
                matchesStatus && matchesQuery
            }
        }
    }

    PullToRefreshBox(
        isRefreshing = state.isLoadingOrders || state.isSyncingOrders,
        onRefresh = { onRefreshOrders(true) },
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Clean Editorial Inline Header
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Orders", style = MaterialTheme.typography.headlineMedium)
                            Text(
                                text = "${state.orders.size} live tracked orders",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            onClick = { onRefreshOrders(true) },
                            shape = RoundedCornerShape(999.dp),
                            color = semantics.pastelViolet.bg,
                            modifier = Modifier.testTag("sync_orders_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (state.isSyncingOrders) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(15.dp),
                                        strokeWidth = 2.dp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.Sync,
                                        contentDescription = "Sync orders",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Text(
                                    text = "Sync",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }

                item {
                    LoopInputField(
                        label = "",
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = "Search order ID, service, link...",
                        leadingIcon = Icons.Outlined.Search,
                        fieldTestTag = "orders_search_input"
                    )
                }

                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(ORDER_STATUS_FILTERS) { status ->
                            PresetPill(
                                label = status,
                                selected = selectedStatus == status,
                                onClick = { selectedStatus = status }
                            )
                        }
                    }
                }

                if (state.ordersError != null) {
                    item {
                        ErrorBanner(
                            message = state.ordersError,
                            onRetry = { onRefreshOrders(false) }
                        )
                    }
                }

                if (filteredOrders.isEmpty() && !state.isLoadingOrders) {
                    item {
                        EmptyStateCard(
                            icon = Icons.AutoMirrored.Outlined.ReceiptLong,
                            title = if (state.orders.isEmpty()) "No Orders Yet" else "No Matching Orders",
                            description = if (state.orders.isEmpty()) {
                                "Your BoostUp GH orders and live delivery counts will appear here."
                            } else {
                                "Try clearing your status filter or search query."
                            },
                            actionLabel = if (state.orders.isEmpty()) "Place First Order" else "Clear Filters",
                            onAction = {
                                if (state.orders.isEmpty()) {
                                    onNavigateToOrder()
                                } else {
                                    searchQuery = ""
                                    selectedStatus = "All"
                                }
                            }
                        )
                    }
                }

                // Accra Kinetic Ledger Order Cards with Delivery Progress Bar
                items(filteredOrders, key = { it.id }) { order ->
                    val pct = when {
                        order.status.equals("completed", true) -> 100
                        order.quantity > 0 && order.remains != null -> {
                            (((order.quantity - order.remains).coerceAtLeast(0).toFloat() / order.quantity.toFloat()) * 100f)
                                .toInt().coerceIn(0, 100)
                        }
                        order.status.equals("in progress", true) || order.status.equals("processing", true) -> 35
                        else -> 0
                    }
                    val barColor = when {
                        order.status.equals("completed", true) -> semantics.success
                        order.status.equals("canceled", true) || order.status.equals("cancelled", true) -> semantics.danger
                        order.status.equals("in progress", true) || order.status.equals("processing", true) -> semantics.warning
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }

                    Surface(
                        onClick = { selectedOrder = order },
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = androidx.compose.foundation.BorderStroke(1.dp, semantics.cardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("order_item_${order.id.take(8)}")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(end = 10.dp)
                                ) {
                                    Text(
                                        text = "#${order.id.take(8)}",
                                        style = TabularMonoSmallStyle,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = order.displayTitle,
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = SecurityValidators.formatGhs(order.totalCost),
                                    style = TabularMoneyStyle,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(fraction = (pct / 100f).coerceIn(0f, 1f))
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(barColor)
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StatusPill(status = order.status)
                                Text(
                                    text = "$pct% delivered",
                                    style = TabularMonoSmallStyle,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    selectedOrder?.let { order ->
        val actionBusy = state.activeOrderActionId == order.id
        ModalBottomSheet(
            onDismissRequest = { selectedOrder = null },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 30.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Order Details", style = MaterialTheme.typography.titleLarge)
                    StatusPill(status = order.status)
                }

                Text(order.displayTitle, style = MaterialTheme.typography.titleMedium)

                OrderDetailRow(label = "Order ID", value = order.id) {
                    clipboard.setText(AnnotatedString(order.id))
                }
                OrderDetailRow(label = "Target Link", value = order.link) {
                    clipboard.setText(AnnotatedString(order.link))
                }
                OrderDetailRow(label = "Quantity", value = order.quantity.toString())
                OrderDetailRow(label = "Charge", value = SecurityValidators.formatGhs(order.totalCost))
                OrderDetailRow(label = "Start Count", value = order.startCount?.toString() ?: "Pending sync")
                OrderDetailRow(label = "Remains", value = order.remains?.toString() ?: "—")
                if (!order.refundStatus.isNullOrBlank()) {
                    OrderDetailRow(label = "Refund", value = order.refundStatus)
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (order.canRefill) {
                        OutlinedButton(
                            onClick = {
                                onRequestRefill(order)
                                selectedOrder = null
                            },
                            enabled = !actionBusy,
                            shape = RoundedCornerShape(999.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("request_refill_button")
                        ) {
                            Icon(Icons.Rounded.Autorenew, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Refill")
                        }
                    }

                    if (order.canCancel) {
                        Button(
                            onClick = {
                                onCancelOrder(order.id)
                                selectedOrder = null
                            },
                            enabled = !actionBusy,
                            shape = RoundedCornerShape(999.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = semantics.danger,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("cancel_order_button")
                        ) {
                            Icon(Icons.Rounded.Cancel, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Cancel")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderDetailRow(
    label: String,
    value: String,
    onCopy: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.width(12.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f, fill = false)
        ) {
            Text(
                text = value,
                style = TabularMonoSmallStyle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )
            if (onCopy != null) {
                IconButton(onClick = onCopy, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = Icons.Outlined.ContentCopy,
                        contentDescription = "Copy $label",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}
