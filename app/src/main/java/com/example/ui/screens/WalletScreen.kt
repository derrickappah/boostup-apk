package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CheckCircle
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.PaymentGatewayOption
import com.example.data.network.SecurityValidators
import com.example.ui.components.AmountPill
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorBanner
import com.example.ui.components.LoopInputField
import com.example.ui.components.LoopPrimaryButton
import com.example.ui.components.PastelIconBox
import com.example.ui.components.PresetPill
import com.example.ui.components.PurpleBalanceCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.LocalFintechColors
import com.example.ui.theme.TabularMoneyCenterStyle
import com.example.ui.theme.TabularMoneyHeroStyle
import com.example.ui.theme.TabularMonoSmallStyle
import com.example.ui.viewmodel.BoostUpUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalletScreen(
    state: BoostUpUiState,
    onRefreshWallet: () -> Unit,
    onVerifyPending: () -> Unit,
    onLaunchCheckout: (PaymentGatewayOption, Double) -> Unit
) {
    val gateways = state.paymentConfig.gateways
    var selectedGatewayId by rememberSaveable(gateways) {
        mutableStateOf(gateways.firstOrNull()?.id ?: "bachs")
    }
    val selectedGateway = gateways.firstOrNull { it.id == selectedGatewayId } ?: gateways.firstOrNull()
    var amountInput by rememberSaveable { mutableStateOf("50") }
    var txFilter by rememberSaveable { mutableStateOf("All") }

    val parsedAmount = amountInput.toDoubleOrNull() ?: 0.0
    val semantics = LocalFintechColors.current
    val balance = state.profile?.balance ?: 0.0

    val totalDeposited by remember(state.transactions) {
        derivedStateOf {
            state.transactions
                .filter { it.type.equals("deposit", true) && it.status.lowercase() in setOf("approved", "completed", "success") }
                .sumOf { it.amount }
        }
    }
    val totalSpent by remember(state.orders) {
        derivedStateOf { state.orders.sumOf { it.totalCost } }
    }

    val filteredTx by remember(state.transactions, txFilter) {
        derivedStateOf {
            when (txFilter) {
                "Deposits" -> state.transactions.filter { it.type.equals("deposit", true) }
                "Orders" -> state.transactions.filter { it.type.equals("order", true) || it.type.equals("debit", true) }
                "Refunds" -> state.transactions.filter { it.type.equals("refund", true) }
                else -> state.transactions
            }
        }
    }

    PullToRefreshBox(
        isRefreshing = state.isLoadingWallet,
        onRefresh = onRefreshWallet,
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Clean Editorial Wallet Header
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Top Up & Wallet", style = MaterialTheme.typography.headlineMedium)
                            Text(
                                text = "Instant GH₵ checkout via BoostUp GH",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            onClick = onVerifyPending,
                            shape = RoundedCornerShape(999.dp),
                            color = semantics.pastelViolet.bg,
                            modifier = Modifier.testTag("verify_pending_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Sync,
                                    contentDescription = "Verify pending",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Verify",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }

                // Purple Balance Card
                item {
                    PurpleBalanceCard {
                        Text(
                            text = "Available Balance",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.82f)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = SecurityValidators.formatGhs(balance),
                            style = TabularMoneyHeroStyle,
                            color = Color.White,
                            modifier = Modifier.testTag("wallet_balance_text")
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color.White.copy(alpha = 0.16f),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                                    Text("Deposited", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.78f))
                                    Text(SecurityValidators.formatGhs(totalDeposited), style = TabularMonoSmallStyle, color = Color.White)
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color.White.copy(alpha = 0.16f),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                                    Text("Spent", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.78f))
                                    Text(SecurityValidators.formatGhs(totalSpent), style = TabularMonoSmallStyle, color = Color.White)
                                }
                            }
                        }
                    }
                }

                if (state.walletError != null) {
                    item {
                        ErrorBanner(message = state.walletError, onRetry = onRefreshWallet)
                    }
                }

                // Row 5 Col 1 & 2 "Top Up" Visual Banner + Floating Gateway Selector
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(0.75.dp, semantics.cardBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .shadow(
                                    elevation = 12.dp,
                                    shape = RoundedCornerShape(20.dp),
                                    ambientColor = Color(0x146C4DF6),
                                    spotColor = Color(0x1E6C4DF6)
                                )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_loop_wallet_topup_1796534769844),
                                    contentDescription = "Instant wallet top-up illustration",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .width(108.dp)
                                        .height(64.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Instant Top Up",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Fund via Mobile Money or card. Balance syncs automatically on return.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2
                                    )
                                }
                            }
                        }

                        Text(
                            text = "Select Payment Gateway",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(gateways, key = { it.id }) { gw ->
                                val chosen = gw.id == selectedGateway?.id
                                Surface(
                                    onClick = { selectedGatewayId = gw.id },
                                    shape = RoundedCornerShape(18.dp),
                                    color = if (chosen) semantics.pastelViolet.bg else MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(
                                        width = if (chosen) 1.5.dp else 0.75.dp,
                                        color = if (chosen) MaterialTheme.colorScheme.primary else semantics.cardBorder
                                    ),
                                    modifier = Modifier
                                        .width(156.dp)
                                        .shadow(
                                            elevation = if (chosen) 12.dp else 8.dp,
                                            shape = RoundedCornerShape(18.dp),
                                            ambientColor = Color(0x146C4DF6),
                                            spotColor = Color(0x1C6C4DF6)
                                        )
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = gw.currency,
                                                style = TabularMonoSmallStyle,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            if (chosen) {
                                                Icon(
                                                    imageVector = Icons.Rounded.CheckCircle,
                                                    contentDescription = "Selected",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = gw.label,
                                            style = MaterialTheme.typography.titleSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "Min ${SecurityValidators.formatGhs(gw.minDeposit)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        // Centered Large Amount + Preset Violet Pills (Exact Row 5 Col 2!)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Amount",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = SecurityValidators.formatGhs(parsedAmount),
                                style = TabularMoneyCenterStyle,
                                textAlign = TextAlign.Center
                            )
                            selectedGateway?.convenienceFeeNote?.let { note ->
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = note,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(listOf(10, 20, 50, 100, 250, 500)) { preset ->
                                    PresetPill(
                                        label = "₵$preset",
                                        selected = parsedAmount == preset.toDouble(),
                                        onClick = { amountInput = preset.toString() }
                                    )
                                }
                            }
                        }

                        LoopInputField(
                            label = "Custom Amount (GH₵)",
                            value = amountInput,
                            onValueChange = { raw -> amountInput = raw.filter { it.isDigit() || it == '.' } },
                            placeholder = "Enter deposit amount",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            fieldTestTag = "deposit_amount_input"
                        )

                        LoopPrimaryButton(
                            text = "Top Up via ${selectedGateway?.label?.substringBefore(" ") ?: "Checkout"}",
                            showArrowBadge = true,
                            loading = state.isLaunchingCheckout,
                            enabled = selectedGateway != null && parsedAmount > 0.0,
                            onClick = {
                                if (selectedGateway != null && parsedAmount > 0.0) {
                                    onLaunchCheckout(selectedGateway, parsedAmount)
                                }
                            },
                            modifier = Modifier.testTag("launch_checkout_button")
                        )
                    }
                }

                // Transaction Ledger
                item {
                    SectionHeader(
                        title = "Transactions",
                        subtitle = "${state.transactions.size} entries"
                    )
                }

                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(listOf("All", "Deposits", "Orders", "Refunds")) { chip ->
                            PresetPill(
                                label = chip,
                                selected = txFilter == chip,
                                onClick = { txFilter = chip }
                            )
                        }
                    }
                }

                if (filteredTx.isEmpty() && !state.isLoadingWallet) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Outlined.AccountBalanceWallet,
                            title = "No Transactions Yet",
                            description = "Choose a gateway above and tap Top Up to fund your BoostUp GH wallet."
                        )
                    }
                }

                items(filteredTx, key = { it.id }) { tx ->
                    val credit = tx.isCredit
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PastelIconBox(
                                icon = if (credit) Icons.Rounded.ArrowDownward else Icons.Rounded.ArrowUpward,
                                colors = if (credit) semantics.pastelMint else semantics.pastelRose,
                                size = 44.dp,
                                cornerRadius = 14.dp,
                                contentDescription = tx.type
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = buildString {
                                        append(tx.type.replaceFirstChar { it.uppercase() })
                                        if (!tx.depositMethod.isNullOrBlank()) {
                                            append(" • ${tx.depositMethod.uppercase()}")
                                        }
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${tx.status.replaceFirstChar { it.uppercase() }} • ${tx.createdAt?.take(16)?.replace("T", " ") ?: tx.referenceCode}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            AmountPill(
                                text = "${if (credit) "+" else "-"}${SecurityValidators.formatGhs(tx.amount)}",
                                isPositive = credit
                            )
                        }
                        HorizontalDivider(color = semantics.cardBorder, thickness = 0.7.dp)
                    }
                }
            }
        }
    }
}
