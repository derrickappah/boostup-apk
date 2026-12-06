package com.example.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.network.SecurityValidators
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorBanner
import com.example.ui.components.LoopInputField
import com.example.ui.components.LoopPrimaryButton
import com.example.ui.components.PastelIconBox
import com.example.ui.components.PresetPill
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.LocalFintechColors
import com.example.ui.theme.TabularMonoSmallStyle
import com.example.ui.viewmodel.BoostUpUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SupportScreen(
    state: BoostUpUiState,
    onRefreshSupport: () -> Unit,
    onSendChatMessage: (String) -> Unit,
    onCreateTicket: (String, String, String?, String, () -> Unit) -> Unit
) {
    var tabIndex by rememberSaveable { mutableIntStateOf(0) } // 0=Live Chat, 1=Tickets, 2=FAQs
    var messageInput by rememberSaveable { mutableStateOf("") }
    var showNewTicketSheet by rememberSaveable { mutableStateOf(false) }
    var faqQuery by rememberSaveable { mutableStateOf("") }
    var expandedFaqId by rememberSaveable { mutableStateOf<String?>(null) }

    val context = LocalContext.current
    val semantics = LocalFintechColors.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Spacer(modifier = Modifier.height(6.dp))

            // Clean inline header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Support",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "24/7 BoostUp GH Help Desk",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = {
                            val cleanWa = SecurityValidators.normalizeGhanaPhone(state.paymentConfig.whatsappNumber)
                                .removePrefix("0")
                            val waUrl = SecurityValidators.validateCheckoutUrl("https://wa.me/233$cleanWa")
                            if (waUrl != null) {
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(waUrl)))
                                }
                            }
                        },
                        shape = RoundedCornerShape(999.dp),
                        color = semantics.pastelMint.bg,
                        modifier = Modifier.height(40.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ChatBubbleOutline,
                                contentDescription = null,
                                tint = semantics.pastelMint.fg,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "WhatsApp",
                                style = MaterialTheme.typography.labelLarge,
                                color = semantics.pastelMint.fg
                            )
                        }
                    }

                    Surface(
                        onClick = onRefreshSupport,
                        shape = CircleShape,
                        color = semantics.subtleSurface,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Refresh support",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }
            }

            // Soft capsule tab switcher matching Loop aesthetic
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = semantics.subtleSurface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val tabs = listOf(
                        Triple(0, "Live Chat", "support_tab_chat"),
                        Triple(1, "Tickets (${state.tickets.size})", "support_tab_tickets"),
                        Triple(2, "FAQs", "support_tab_faqs")
                    )
                    tabs.forEach { (idx, label, tag) ->
                        val selected = tabIndex == idx
                        Surface(
                            onClick = { tabIndex = idx },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) MaterialTheme.colorScheme.surface else Color.Transparent,
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                                .testTag(tag)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            if (state.supportError != null) {
                ErrorBanner(message = state.supportError, onRetry = onRefreshSupport)
            }

            when (tabIndex) {
                0 -> {
                    // Live Chat View
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(vertical = 4.dp)
                    ) {
                        if (state.messages.isEmpty()) {
                            item {
                                EmptyStateCard(
                                    icon = Icons.Outlined.Forum,
                                    title = "Start a Live Conversation",
                                    description = "Ask about deposits, order speeds, refills, or bulk pricing. Our team replies right here."
                                )
                            }
                        }
                        items(state.messages, key = { it.id }) { msg ->
                            val isMe = msg.senderRole.equals("user", ignoreCase = true) ||
                                msg.senderId == state.profile?.id
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                if (!isMe) {
                                    PastelIconBox(
                                        icon = Icons.Rounded.SupportAgent,
                                        colors = semantics.pastelViolet,
                                        size = 32.dp,
                                        cornerRadius = 10.dp
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                }
                                Surface(
                                    shape = RoundedCornerShape(
                                        topStart = 18.dp,
                                        topEnd = 18.dp,
                                        bottomStart = if (isMe) 18.dp else 6.dp,
                                        bottomEnd = if (isMe) 6.dp else 18.dp
                                    ),
                                    color = if (isMe) MaterialTheme.colorScheme.primary else semantics.subtleSurface,
                                    modifier = Modifier.widthIn(max = 290.dp)
                                ) {
                                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                                        if (!isMe) {
                                            Text(
                                                text = "BoostUp Support",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                        }
                                        Text(
                                            text = msg.content,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = if (isMe) Color.White else MaterialTheme.colorScheme.onSurface
                                        )
                                        if (!msg.createdAt.isNullOrBlank()) {
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = msg.createdAt.take(16).replace("T", " "),
                                                style = TabularMonoSmallStyle,
                                                color = if (isMe) Color.White.copy(alpha = 0.72f) else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Clean floating borderless composer
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LoopInputField(
                            label = "",
                            value = messageInput,
                            onValueChange = { messageInput = it },
                            placeholder = "Write a message...",
                            singleLine = false,
                            maxLines = 3,
                            fieldTestTag = "support_chat_input",
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            onClick = {
                                val text = messageInput.trim()
                                if (text.isNotEmpty() && !state.isSendingMessage) {
                                    messageInput = ""
                                    onSendChatMessage(text)
                                }
                            },
                            enabled = !state.isSendingMessage && messageInput.isNotBlank(),
                            shape = CircleShape,
                            color = if (!state.isSendingMessage && messageInput.isNotBlank()) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                            },
                            modifier = Modifier
                                .size(50.dp)
                                .testTag("send_chat_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (state.isSendingMessage) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        strokeWidth = 2.dp,
                                        color = Color.White
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.Send,
                                        contentDescription = "Send message",
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                1 -> {
                    // Support Tickets Tab
                    SectionHeader(
                        title = "Your Tickets",
                        subtitle = "Order refills, deposits, and account help",
                        actionLabel = "+ New",
                        onAction = { showNewTicketSheet = true }
                    )

                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        if (state.tickets.isEmpty()) {
                            item {
                                EmptyStateCard(
                                    icon = Icons.Outlined.ConfirmationNumber,
                                    title = "No Tickets Submitted",
                                    description = "Open a structured ticket for order refills, stuck payments, or account assistance.",
                                    actionLabel = "Create Ticket",
                                    onAction = { showNewTicketSheet = true }
                                )
                            }
                        }
                        items(state.tickets, key = { it.id }) { ticket ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                PastelIconBox(
                                    icon = Icons.Outlined.ConfirmationNumber,
                                    colors = semantics.pastelSky,
                                    size = 44.dp,
                                    cornerRadius = 14.dp
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = ticket.category.replace("_", " ").replaceFirstChar { it.uppercase() } +
                                            (ticket.subcategory?.takeIf { it.isNotBlank() && it != ticket.category }
                                                ?.let { " • ${it.replace("_", " ")}" } ?: ""),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    val metaParts = buildList {
                                        add("#${ticket.id.take(8)}")
                                        if (!ticket.orderId.isNullOrBlank()) {
                                            add("Order #${ticket.orderId.take(8)}")
                                        }
                                        if (!ticket.createdAt.isNullOrBlank()) {
                                            add(ticket.createdAt.take(10))
                                        }
                                    }
                                    Text(
                                        text = metaParts.joinToString(" • "),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                StatusPill(status = ticket.status)
                            }
                            HorizontalDivider(color = semantics.divider)
                        }
                    }
                }

                2 -> {
                    // FAQs Tab
                    LoopInputField(
                        label = "",
                        value = faqQuery,
                        onValueChange = { faqQuery = it },
                        placeholder = "Search help articles & FAQs...",
                        leadingIcon = Icons.Outlined.Search
                    )

                    val filteredFaqs = remember(state.faqs, faqQuery) {
                        val q = faqQuery.trim()
                        if (q.isEmpty()) state.faqs
                        else state.faqs.filter {
                            it.question.contains(q, true) || it.answer.contains(q, true)
                        }
                    }

                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        if (filteredFaqs.isEmpty()) {
                            item {
                                EmptyStateCard(
                                    icon = Icons.Outlined.HelpOutline,
                                    title = "No FAQs Found",
                                    description = "Refresh to pull the latest FAQ articles from BoostUp GH, or message Live Chat anytime.",
                                    actionLabel = "Refresh FAQs",
                                    onAction = onRefreshSupport
                                )
                            }
                        }
                        items(filteredFaqs, key = { it.id }) { faq ->
                            val expanded = expandedFaqId == faq.id
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { expandedFaqId = if (expanded) null else faq.id }
                                    .padding(vertical = 14.dp, horizontal = 4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = faq.question,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Icon(
                                        imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                        contentDescription = if (expanded) "Collapse" else "Expand",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                                AnimatedVisibility(visible = expanded) {
                                    Text(
                                        text = faq.answer,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(top = 10.dp)
                                    )
                                }
                            }
                            HorizontalDivider(color = semantics.divider)
                        }
                    }
                }
            }
        }
    }

    if (showNewTicketSheet) {
        var category by rememberSaveable { mutableStateOf("order_issue") }
        var orderIdInput by rememberSaveable { mutableStateOf("") }
        var detailsInput by rememberSaveable { mutableStateOf("") }

        ModalBottomSheet(
            onDismissRequest = { showNewTicketSheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp)
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "New Support Ticket",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val cats = listOf(
                        "order_issue" to "Order Issue",
                        "payment" to "Deposit",
                        "refill" to "Refill",
                        "general" to "General"
                    )
                    items(cats) { (key, label) ->
                        PresetPill(
                            label = label,
                            selected = category == key,
                            onClick = { category = key }
                        )
                    }
                }

                LoopInputField(
                    label = "Order ID (Optional)",
                    value = orderIdInput,
                    onValueChange = { orderIdInput = it },
                    placeholder = "Paste order reference if applicable"
                )

                LoopInputField(
                    label = "How can we help?",
                    value = detailsInput,
                    onValueChange = { detailsInput = it },
                    placeholder = "Describe your order, refill, or deposit question...",
                    singleLine = false,
                    minLines = 4,
                    maxLines = 7,
                    fieldTestTag = "ticket_message_input"
                )

                LoopPrimaryButton(
                    text = "Submit Ticket",
                    loading = state.isSendingMessage,
                    enabled = detailsInput.trim().length >= 5,
                    showArrowBadge = true,
                    onClick = {
                        onCreateTicket(
                            category,
                            category,
                            orderIdInput.takeIf { it.isNotBlank() },
                            detailsInput
                        ) {
                            showNewTicketSheet = false
                        }
                    },
                    modifier = Modifier.testTag("submit_ticket_button")
                )

                Text(
                    text = "Live support replies directly inside your BoostUp GH inbox.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
