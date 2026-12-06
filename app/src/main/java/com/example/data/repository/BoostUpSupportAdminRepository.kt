package com.example.data.repository

import android.net.Uri
import com.example.data.model.AdminDashboardStats
import com.example.data.model.FaqItem
import com.example.data.model.OrderRecord
import com.example.data.model.SmmService
import com.example.data.model.SupportConversation
import com.example.data.model.SupportMessage
import com.example.data.model.SupportTicket
import com.example.data.model.TransactionRecord
import com.example.data.model.UserProfile
import com.example.data.network.ApiException
import org.json.JSONObject

class BoostUpSupportAdminRepository(
    private val auth: BoostUpAuthRepository
) {

    // ────────────────────────── SUPPORT & FAQS ──────────────────────────

    suspend fun fetchFaqs(): Result<List<FaqItem>> = runCatching {
        val session = auth.getValidSession()
        val select = Uri.encode("id,question,answer,order")
        val url = "${session.supabaseUrl}/rest/v1/faqs?published=eq.true&select=$select&order=order.asc"
        var res = auth.client.get(url, auth.supabaseHeaders(session))
        if (!res.isSuccessful) {
            // Fallback if published column differs
            res = auth.client.get(
                "${session.supabaseUrl}/rest/v1/faqs?select=$select&order=order.asc",
                auth.supabaseHeaders(session)
            )
        }
        if (!res.isSuccessful) return@runCatching emptyList()
        auth.client.parseList<FaqItem>(res.body)
    }

    suspend fun getOrCreateConversation(): Result<SupportConversation> = runCatching {
        val session = auth.getValidSession()
        val uid = Uri.encode(session.userId)
        val select = Uri.encode("id,user_id,status,subject,priority,created_at,last_message_at")
        val existingRes = auth.client.get(
            url = "${session.supabaseUrl}/rest/v1/conversations?user_id=eq.$uid&select=$select&order=last_message_at.desc.nullslast&limit=1",
            headers = auth.supabaseHeaders(session)
        )
        if (existingRes.isSuccessful) {
            val found = auth.client.parseList<SupportConversation>(existingRes.body).firstOrNull()
            if (found != null) return@runCatching found
        }

        val createBody = JSONObject()
            .put("user_id", session.userId)
            .put("status", "open")
            .put("subject", "Live Support Chat")
        val createRes = auth.client.postJson(
            url = "${session.supabaseUrl}/rest/v1/conversations?select=$select",
            jsonBody = createBody,
            headers = auth.supabaseHeaders(session, prefer = "return=representation")
        )
        if (!createRes.isSuccessful) {
            throw ApiException(createRes.code, auth.client.extractErrorMessage(createRes, "Could not start support chat"))
        }
        auth.client.parseList<SupportConversation>(createRes.body).firstOrNull()
            ?: throw ApiException(500, "Failed to initialize support conversation.")
    }

    suspend fun fetchMessages(conversationId: String): Result<List<SupportMessage>> = runCatching {
        val session = auth.getValidSession()
        val cid = Uri.encode(conversationId)
        val select = Uri.encode("id,conversation_id,ticket_id,sender_id,sender_role,content,created_at")
        val url = "${session.supabaseUrl}/rest/v1/messages?conversation_id=eq.$cid&select=$select&order=created_at.asc&limit=150"
        val res = auth.client.get(url, auth.supabaseHeaders(session))
        if (!res.isSuccessful) {
            throw ApiException(res.code, auth.client.extractErrorMessage(res, "Failed to load messages"))
        }
        auth.client.parseList<SupportMessage>(res.body)
    }

    suspend fun sendMessage(
        conversationId: String,
        content: String,
        senderRole: String = "user"
    ): Result<SupportMessage> = runCatching {
        val trimmed = content.trim()
        if (trimmed.isEmpty()) throw IllegalArgumentException("Message cannot be empty.")
        val session = auth.getValidSession()
        val select = Uri.encode("id,conversation_id,ticket_id,sender_id,sender_role,content,created_at")
        val body = JSONObject()
            .put("conversation_id", conversationId)
            .put("sender_id", session.userId)
            .put("sender_role", senderRole)
            .put("content", trimmed)

        val res = auth.client.postJson(
            url = "${session.supabaseUrl}/rest/v1/messages?select=$select",
            jsonBody = body,
            headers = auth.supabaseHeaders(session, prefer = "return=representation")
        )
        if (!res.isSuccessful) {
            throw ApiException(res.code, auth.client.extractErrorMessage(res, "Failed to send message"))
        }
        auth.client.parseList<SupportMessage>(res.body).firstOrNull()
            ?: SupportMessage(
                id = System.currentTimeMillis().toString(),
                conversationId = conversationId,
                senderId = session.userId,
                senderRole = senderRole,
                content = trimmed
            )
    }

    suspend fun fetchMyTickets(): Result<List<SupportTicket>> = runCatching {
        val session = auth.getValidSession()
        val uid = Uri.encode(session.userId)
        val select = Uri.encode("id,user_id,category,subcategory,order_id,status,created_at,updated_at")
        val url = "${session.supabaseUrl}/rest/v1/tickets?user_id=eq.$uid&select=$select&order=created_at.desc&limit=50"
        val res = auth.client.get(url, auth.supabaseHeaders(session))
        if (!res.isSuccessful) return@runCatching emptyList()
        auth.client.parseList<SupportTicket>(res.body)
    }

    suspend fun createSupportTicket(
        category: String,
        subcategory: String,
        orderId: String?,
        message: String
    ): Result<SupportTicket> = runCatching {
        val trimmedMsg = message.trim()
        if (trimmedMsg.length < 5) {
            throw IllegalArgumentException("Please describe your issue in at least 5 characters.")
        }
        val session = auth.getValidSession()
        val select = Uri.encode("id,user_id,category,subcategory,order_id,status,created_at,updated_at")
        val ticketBody = JSONObject()
            .put("user_id", session.userId)
            .put("category", category)
            .put("subcategory", subcategory)
            .put("status", "open")
        if (!orderId.isNullOrBlank()) {
            ticketBody.put("order_id", orderId.trim())
        }

        val res = auth.client.postJson(
            url = "${session.supabaseUrl}/rest/v1/tickets?select=$select",
            jsonBody = ticketBody,
            headers = auth.supabaseHeaders(session, prefer = "return=representation")
        )
        if (!res.isSuccessful) {
            throw ApiException(res.code, auth.client.extractErrorMessage(res, "Failed to create ticket"))
        }
        val created = auth.client.parseList<SupportTicket>(res.body).firstOrNull()
            ?: throw ApiException(500, "Ticket created but response was empty.")

        // Also attach initial message into messages table linked to ticket/conversation
        runCatching {
            val conv = getOrCreateConversation().getOrNull()
            val msgBody = JSONObject()
                .put("ticket_id", created.id)
                .put("sender_id", session.userId)
                .put("sender_role", "user")
                .put("content", "[${category.uppercase()}]${if (!orderId.isNullOrBlank()) " Order #$orderId: " else " "}$trimmedMsg")
            if (conv != null) msgBody.put("conversation_id", conv.id)
            auth.client.postJson(
                url = "${session.supabaseUrl}/rest/v1/messages",
                jsonBody = msgBody,
                headers = auth.supabaseHeaders(session)
            )
        }
        created
    }

    // ────────────────────────── ADMIN CONSOLE ──────────────────────────

    suspend fun fetchAdminStats(daysBack: Int? = null): Result<AdminDashboardStats> = runCatching {
        val session = auth.getValidSession()
        val body = JSONObject()
        if (daysBack != null) {
            val nowMs = System.currentTimeMillis()
            val startMs = nowMs - (daysBack.toLong() * 24L * 3600L * 1000L)
            val isoFormat = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", java.util.Locale.US).apply {
                timeZone = java.util.TimeZone.getTimeZone("UTC")
            }
            body.put("dateRangeStart", isoFormat.format(java.util.Date(startMs)))
            body.put("dateRangeEnd", isoFormat.format(java.util.Date(nowMs)))
        }
        val res = auth.client.postJson(
            url = "${session.baseUrl}/api/admin/dashboard-stats",
            jsonBody = body,
            headers = auth.vercelHeaders(session)
        )
        if (!res.isSuccessful) {
            throw ApiException(res.code, auth.client.extractErrorMessage(res, "Failed to load admin stats"))
        }
        val obj = runCatching { JSONObject(res.body) }.getOrNull() ?: JSONObject()
        val root = obj.optJSONObject("stats") ?: obj.optJSONObject("data") ?: obj
        AdminDashboardStats(
            totalRevenue = root.optDouble("total_revenue", root.optDouble("totalRevenue", 0.0)),
            totalDeposits = root.optDouble("total_deposits", root.optDouble("totalDeposits", 0.0)),
            totalOrders = root.optInt("total_orders", root.optInt("totalOrders", 0)),
            pendingOrders = root.optInt("pending_orders", root.optInt("pendingOrders", 0)),
            completedOrders = root.optInt("completed_orders", root.optInt("completedOrders", 0)),
            totalUsers = root.optInt("total_users", root.optInt("totalUsers", 0)),
            activeUsers = root.optInt("active_users", root.optInt("activeUsers", 0)),
            openTickets = root.optInt("open_tickets", root.optInt("openTickets", 0))
        )
    }

    suspend fun fetchAdminOrders(statusFilter: String = "all", search: String = ""): Result<List<OrderRecord>> = runCatching {
        val session = auth.getValidSession()
        val body = JSONObject()
            .put("page", 1)
            .put("limit", 60)
        if (statusFilter != "all") body.put("status", statusFilter)
        if (search.isNotBlank()) body.put("search", search.trim())

        val res = auth.client.postJson(
            url = "${session.baseUrl}/api/admin/orders-list",
            jsonBody = body,
            headers = auth.vercelHeaders(session)
        )
        if (res.isSuccessful) {
            val obj = runCatching { JSONObject(res.body) }.getOrNull()
            val arr = obj?.optJSONArray("orders")
            if (arr != null) {
                return@runCatching auth.client.parseList<OrderRecord>(arr.toString())
            }
        }
        // Fallback direct admin Supabase query
        val select = Uri.encode(
            "id,user_id,service_id,promotion_package_id,link,quantity,total_cost,status,start_count,remains,refund_status,created_at,services(id,name,platform),profiles(id,name,email,phone_number)"
        )
        val statusParam = if (statusFilter != "all") "&status=eq.${Uri.encode(statusFilter)}" else ""
        val fallback = auth.client.get(
            url = "${session.supabaseUrl}/rest/v1/orders?select=$select$statusParam&order=created_at.desc&limit=60",
            headers = auth.supabaseHeaders(session)
        )
        if (!fallback.isSuccessful) {
            throw ApiException(fallback.code, auth.client.extractErrorMessage(fallback, "Failed to load admin orders"))
        }
        auth.client.parseList<OrderRecord>(fallback.body)
    }

    suspend fun adminRetryOrder(orderId: String): Result<String> = runCatching {
        val session = auth.getValidSession()
        val res = auth.client.postJson(
            url = "${session.baseUrl}/api/admin/retry-order",
            jsonBody = JSONObject().put("order_id", orderId),
            headers = auth.vercelHeaders(session)
        )
        if (!res.isSuccessful) {
            throw ApiException(res.code, auth.client.extractErrorMessage(res, "Retry failed"))
        }
        "Order retry submitted to provider."
    }

    suspend fun fetchPendingDeposits(): Result<List<TransactionRecord>> = runCatching {
        val session = auth.getValidSession()
        val select = Uri.encode(
            "id,user_id,type,amount,status,deposit_method,paystack_reference,korapay_reference,moolre_reference,manual_reference,client_reference,created_at,profiles(id,name,email,phone_number)"
        )
        val url = "${session.supabaseUrl}/rest/v1/transactions?type=eq.deposit&status=eq.pending&select=$select&order=created_at.desc&limit=50"
        val res = auth.client.get(url, auth.supabaseHeaders(session))
        if (!res.isSuccessful) {
            throw ApiException(res.code, auth.client.extractErrorMessage(res, "Failed to load pending deposits"))
        }
        auth.client.parseList<TransactionRecord>(res.body)
    }

    suspend fun approveDeposit(tx: TransactionRecord): Result<String> = runCatching {
        val session = auth.getValidSession()
        val body = JSONObject()
            .put("transaction_id", tx.id)
            .put("payment_method", tx.depositMethod ?: "manual")
            .put("payment_status", "success")
            .put("payment_reference", tx.referenceCode)
        val res = auth.client.postJson(
            url = "${session.baseUrl}/api/approve-deposit-universal",
            jsonBody = body,
            headers = auth.vercelHeaders(session)
        )
        if (!res.isSuccessful) {
            throw ApiException(res.code, auth.client.extractErrorMessage(res, "Approval failed"))
        }
        "Deposit approved and wallet credited."
    }

    suspend fun rejectDeposit(transactionId: String): Result<String> = runCatching {
        val session = auth.getValidSession()
        val res = auth.client.postJson(
            url = "${session.baseUrl}/api/reject-transaction",
            jsonBody = JSONObject().put("transaction_id", transactionId),
            headers = auth.vercelHeaders(session)
        )
        if (!res.isSuccessful) {
            throw ApiException(res.code, auth.client.extractErrorMessage(res, "Rejection failed"))
        }
        "Pending deposit rejected."
    }

    suspend fun fetchAdminServices(): Result<List<SmmService>> = runCatching {
        val session = auth.getValidSession()
        val select = Uri.encode("id,api_service_id,name,description,platform,rate,rate_unit,min_quantity,max_quantity,service_type,enabled,display_order")
        val res = auth.client.get(
            url = "${session.supabaseUrl}/rest/v1/services?select=$select&order=display_order.asc.nullslast,created_at.desc&limit=200",
            headers = auth.supabaseHeaders(session)
        )
        if (!res.isSuccessful) {
            throw ApiException(res.code, auth.client.extractErrorMessage(res, "Failed to load admin services"))
        }
        auth.client.parseList<SmmService>(res.body)
    }

    suspend fun updateService(
        serviceId: String,
        enabled: Boolean,
        rate: Double,
        minQty: Int,
        maxQty: Int
    ): Result<String> = runCatching {
        val session = auth.getValidSession()
        val body = JSONObject()
            .put("enabled", enabled)
            .put("rate", rate)
            .put("min_quantity", minQty)
            .put("max_quantity", maxQty)
        val res = auth.client.patchJson(
            url = "${session.supabaseUrl}/rest/v1/services?id=eq.${Uri.encode(serviceId)}",
            jsonBody = body,
            headers = auth.supabaseHeaders(session, prefer = "return=minimal")
        )
        if (!res.isSuccessful) {
            throw ApiException(res.code, auth.client.extractErrorMessage(res, "Service update failed"))
        }
        "Service updated."
    }

    suspend fun fetchAdminUsers(query: String = ""): Result<List<UserProfile>> = runCatching {
        val session = auth.getValidSession()
        val select = Uri.encode("id,email,name,balance,role,phone_number,created_at")
        val trimmed = query.trim()
        val url = if (trimmed.isNotBlank()) {
            val encoded = Uri.encode("%$trimmed%")
            "${session.supabaseUrl}/rest/v1/profiles?select=$select&or=(name.ilike.$encoded,email.ilike.$encoded,phone_number.ilike.$encoded)&order=created_at.desc&limit=60"
        } else {
            "${session.supabaseUrl}/rest/v1/profiles?select=$select&order=created_at.desc&limit=60"
        }
        val res = auth.client.get(url, auth.supabaseHeaders(session))
        if (!res.isSuccessful) {
            throw ApiException(res.code, auth.client.extractErrorMessage(res, "Failed to load users"))
        }
        auth.client.parseList<UserProfile>(res.body)
    }

    suspend fun updateUserBalance(
        userId: String,
        action: String, // "add" or "subtract"
        amount: Double,
        reason: String
    ): Result<String> = runCatching {
        if (amount <= 0.0) throw IllegalArgumentException("Amount must be greater than zero.")
        val session = auth.getValidSession()
        val body = JSONObject()
            .put("userId", userId)
            .put("action", action)
            .put("amount", amount)
            .put("reason", reason.trim().ifBlank { "Admin mobile adjustment" })
        val res = auth.client.postJson(
            url = "${session.baseUrl}/api/admin/update-user-balance",
            jsonBody = body,
            headers = auth.vercelHeaders(session)
        )
        if (!res.isSuccessful) {
            throw ApiException(res.code, auth.client.extractErrorMessage(res, "Balance adjustment failed"))
        }
        "User balance updated."
    }
}
