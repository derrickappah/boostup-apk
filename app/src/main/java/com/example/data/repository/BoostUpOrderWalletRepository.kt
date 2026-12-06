package com.example.data.repository

import android.net.Uri
import com.example.data.model.AppSettingRow
import com.example.data.model.CheckoutLaunchResult
import com.example.data.model.MassOrderExecutionResult
import com.example.data.model.MassOrderParsedLine
import com.example.data.model.OrderRecord
import com.example.data.model.PaymentConfig
import com.example.data.model.PaymentGatewayOption
import com.example.data.model.PromoPackage
import com.example.data.model.SmmService
import com.example.data.model.TransactionRecord
import com.example.data.network.ApiException
import com.example.data.network.SecurityValidators
import kotlinx.coroutines.delay
import org.json.JSONArray
import org.json.JSONObject

class BoostUpOrderWalletRepository(
    private val auth: BoostUpAuthRepository
) {

    suspend fun fetchServices(isSellerOrAdmin: Boolean): Result<List<SmmService>> = runCatching {
        val session = auth.getValidSession()
        val primarySelect = "id,api_service_id,name,description,platform,rate,rate_unit,min_quantity,max_quantity,service_type,enabled,refill_enabled,cancel_enabled,is_combo,seller_only,display_order"
        val fallbackSelect = "id,name,description,platform,rate,min_quantity,max_quantity,service_type,enabled,is_combo,display_order"

        var res = auth.client.get(
            url = "${session.supabaseUrl}/rest/v1/services?enabled=eq.true&select=$primarySelect&order=display_order.asc.nullslast,created_at.desc",
            headers = auth.supabaseHeaders(session)
        )
        if (!res.isSuccessful && res.code == 400) {
            res = auth.client.get(
                url = "${session.supabaseUrl}/rest/v1/services?enabled=eq.true&select=$fallbackSelect&order=display_order.asc.nullslast",
                headers = auth.supabaseHeaders(session)
            )
        }
        if (!res.isSuccessful) {
            throw ApiException(res.code, auth.client.extractErrorMessage(res, "Failed to load services"))
        }
        val list = auth.client.parseList<SmmService>(res.body)
        if (isSellerOrAdmin) list else list.filter { it.sellerOnly != true }
    }

    suspend fun fetchPromoPackages(): Result<List<PromoPackage>> = runCatching {
        val session = auth.getValidSession()
        val url = "${session.supabaseUrl}/rest/v1/promotion_packages" +
            "?enabled=eq.true&select=id,name,description,platform,price,quantity,min_quantity,max_quantity,enabled&order=price.asc"
        val res = auth.client.get(url, auth.supabaseHeaders(session))
        if (!res.isSuccessful) return@runCatching emptyList()
        auth.client.parseList<PromoPackage>(res.body)
    }

    suspend fun placeSingleOrder(
        service: SmmService,
        rawLink: String,
        quantity: Int,
        comments: String? = null,
        dripFeedEnabled: Boolean = false,
        dripRuns: Int = 1,
        dripIntervalMinutes: Int = 30
    ): Result<String> = runCatching {
        val session = auth.getValidSession()
        val (cleanLink, linkErr) = SecurityValidators.sanitizeOrderLink(rawLink)
        if (linkErr != null || cleanLink == null) {
            throw IllegalArgumentException(linkErr ?: "Invalid link")
        }
        if (quantity < service.minQuantity || quantity > service.maxQuantity) {
            throw IllegalArgumentException("Quantity must be between ${service.minQuantity} and ${service.maxQuantity}.")
        }
        if (service.requiresComments && comments.isNullOrBlank()) {
            throw IllegalArgumentException("This service requires custom comments (one per line).")
        }

        val runsToSubmit = if (dripFeedEnabled) dripRuns.coerceIn(1, 20) else 1
        var successCount = 0
        var lastError: String? = null

        for (runIndex in 1..runsToSubmit) {
            val cost = service.calculateCost(quantity, 1)
            val payload = JSONObject()
                .put("service_id", service.id)
                .put("link", cleanLink)
                .put("quantity", quantity)
                .put("total_cost", cost)
            if (!comments.isNullOrBlank()) {
                payload.put("comments", comments.trim())
            }
            if (dripFeedEnabled) {
                payload.put("drip_feed", true)
                payload.put("runs", runsToSubmit)
                payload.put("interval", dripIntervalMinutes)
            }

            val res = auth.client.postJson(
                url = "${session.baseUrl}/api/order/create",
                jsonBody = payload,
                headers = auth.vercelHeaders(session)
            )
            if (res.isSuccessful) {
                successCount++
            } else {
                lastError = auth.client.extractErrorMessage(res, "Order failed")
                break
            }
            if (runIndex < runsToSubmit) {
                delay(350)
            }
        }

        if (successCount == 0) {
            throw ApiException(400, lastError ?: "Order submission failed.")
        }
        if (runsToSubmit > 1) {
            "Submitted $successCount/$runsToSubmit drip-feed runs for ${service.name}."
        } else {
            "Order placed for ${service.name}!"
        }
    }

    suspend fun placePromoPackageOrder(
        promo: PromoPackage,
        rawLink: String,
        quantity: Int
    ): Result<String> = runCatching {
        val session = auth.getValidSession()
        val (cleanLink, linkErr) = SecurityValidators.sanitizeOrderLink(rawLink)
        if (linkErr != null || cleanLink == null) {
            throw IllegalArgumentException(linkErr ?: "Invalid link")
        }
        val effectiveQty = if (quantity > 0) quantity else (promo.quantity ?: promo.minQuantity ?: 100)
        val payload = JSONObject()
            .put("package_id", promo.id)
            .put("link", cleanLink)
            .put("quantity", effectiveQty)
            .put("total_cost", promo.price)

        val res = auth.client.postJson(
            url = "${session.baseUrl}/api/order/create",
            jsonBody = payload,
            headers = auth.vercelHeaders(session)
        )
        if (!res.isSuccessful) {
            throw ApiException(res.code, auth.client.extractErrorMessage(res, "Package order failed"))
        }
        "Promo package '${promo.name}' ordered!"
    }

    suspend fun submitMassOrders(
        validLines: List<MassOrderParsedLine>
    ): List<MassOrderExecutionResult> {
        val results = mutableListOf<MassOrderExecutionResult>()
        for (line in validLines) {
            val svc = line.matchedService
            if (svc == null || line.error != null) {
                results += MassOrderExecutionResult(
                    lineNumber = line.lineNumber,
                    serviceName = svc?.name ?: line.serviceIdQuery,
                    success = false,
                    message = line.error ?: "Invalid line"
                )
                continue
            }
            val r = placeSingleOrder(
                service = svc,
                rawLink = line.link,
                quantity = line.quantity
            )
            results += MassOrderExecutionResult(
                lineNumber = line.lineNumber,
                serviceName = svc.name,
                success = r.isSuccess,
                message = r.getOrElse { it.message ?: "Failed" }
            )
            delay(250)
        }
        return results
    }

    suspend fun fetchMyOrders(): Result<List<OrderRecord>> = runCatching {
        val session = auth.getValidSession()
        val uid = Uri.encode(session.userId)
        val select = Uri.encode(
            "id,user_id,service_id,promotion_package_id,link,quantity,total_cost,status,start_count,remains,refund_status,created_at,services(id,name,platform,refill_enabled,cancel_enabled),promotion_packages(id,name,platform)"
        )
        val url = "${session.supabaseUrl}/rest/v1/orders?user_id=eq.$uid&select=$select&order=created_at.desc&limit=100"
        val res = auth.client.get(url, auth.supabaseHeaders(session))
        if (!res.isSuccessful) {
            throw ApiException(res.code, auth.client.extractErrorMessage(res, "Failed to load orders"))
        }
        auth.client.parseList<OrderRecord>(res.body)
    }

    suspend fun syncOrdersStatus(orderIds: List<String>): Result<String> = runCatching {
        val session = auth.getValidSession()
        val payload = JSONObject()
        if (orderIds.isNotEmpty()) {
            payload.put("order_ids", JSONArray(orderIds.take(50)))
        }
        val res = auth.client.postJson(
            url = "${session.baseUrl}/api/check-orders-status",
            jsonBody = payload,
            headers = auth.vercelHeaders(session)
        )
        if (!res.isSuccessful) {
            throw ApiException(res.code, auth.client.extractErrorMessage(res, "Status sync failed"))
        }
        "Order statuses synced with providers."
    }

    suspend fun cancelOrder(orderId: String): Result<String> = runCatching {
        val session = auth.getValidSession()
        val payload = JSONObject().put("order_id", orderId)
        val res = auth.client.postJson(
            url = "${session.baseUrl}/api/order/cancel",
            jsonBody = payload,
            headers = auth.vercelHeaders(session)
        )
        if (!res.isSuccessful) {
            throw ApiException(res.code, auth.client.extractErrorMessage(res, "Cancel request failed"))
        }
        val obj = runCatching { JSONObject(res.body) }.getOrNull()
        obj?.optString("message")?.takeIf { it.isNotBlank() }
            ?: "Cancellation request sent. Status & refund will update on sync."
    }

    suspend fun fetchPaymentConfig(): Result<PaymentConfig> = runCatching {
        val session = auth.getValidSession()
        val url = "${session.supabaseUrl}/rest/v1/app_settings?select=key,value"
        val res = auth.client.get(url, auth.supabaseHeaders(session))
        val map = if (res.isSuccessful) {
            auth.client.parseList<AppSettingRow>(res.body).associate { it.key to (it.value ?: "") }
        } else {
            emptyMap()
        }

        fun isEnabled(key: String, defaultValue: Boolean): Boolean {
            val raw = map["payment_method_${key}_enabled"] ?: return defaultValue
            return raw.equals("true", ignoreCase = true) || raw == "1"
        }

        fun minFor(key: String, fallback: Double): Double {
            return map["payment_method_${key}_min_deposit"]?.toDoubleOrNull() ?: fallback
        }

        val allGateways = mapOf(
            "bachs" to PaymentGatewayOption(
                id = "bachs",
                label = "Bachs Pay (MoMo & Card)",
                subtitle = "Instant Ghana Mobile Money & Card checkout",
                minDeposit = minFor("bachs", 1.0),
                maxDeposit = 10000.0,
                convenienceFeeNote = "GH₵ 0.50 checkout fee; full amount credited"
            ),
            "expresspay" to PaymentGatewayOption(
                id = "expresspay",
                label = "expressPay",
                subtitle = "MTN MoMo, Telecel Cash, AT Money & Visa/Mastercard",
                minDeposit = minFor("expresspay", 1.0),
                maxDeposit = 5000.0,
                convenienceFeeNote = "GH₵ 0.50 checkout fee; full amount credited"
            ),
            "moolre_web" to PaymentGatewayOption(
                id = "moolre_web",
                label = "Moolre Web Checkout",
                subtitle = "Fast Mobile Money hosted checkout",
                minDeposit = minFor("moolre_web", 1.0),
                maxDeposit = 1000.0
            ),
            "hubtel" to PaymentGatewayOption(
                id = "hubtel",
                label = "Hubtel Checkout",
                subtitle = "Hubtel Mobile Money & Card redirect",
                minDeposit = minFor("hubtel", 1.0),
                maxDeposit = 5000.0
            ),
            "korapay_ghs" to PaymentGatewayOption(
                id = "korapay_ghs",
                label = "KoraPay (GHS)",
                subtitle = "Pay directly in Ghanaian Cedis",
                minDeposit = minFor("korapay_ghs", 1.0),
                maxDeposit = 50000.0,
                currency = "GHS"
            ),
            "korapay_ngn" to PaymentGatewayOption(
                id = "korapay_ngn",
                label = "KoraPay (NGN -> GHS)",
                subtitle = "Pay in Naira, auto-credited in GH₵",
                minDeposit = minFor("korapay_ngn", 1.0),
                maxDeposit = 50000.0,
                currency = "NGN"
            ),
            "paystack" to PaymentGatewayOption(
                id = "paystack",
                label = "Paystack",
                subtitle = "Card & Mobile Money via Paystack",
                minDeposit = minFor("paystack", 10.0),
                maxDeposit = 10000.0
            )
        )

        val defaultOrder = listOf("bachs", "expresspay", "moolre_web", "hubtel", "korapay_ghs", "korapay_ngn", "paystack")
        val order = runCatching {
            val raw = map["payment_methods_order"]
            if (!raw.isNullOrBlank() && raw.trim().startsWith("[")) {
                val arr = JSONArray(raw)
                List(arr.length()) { arr.optString(it) }.filter { it in allGateways.keys }
            } else {
                defaultOrder
            }
        }.getOrDefault(defaultOrder).ifEmpty { defaultOrder }

        val enabledList = order.mapNotNull { id ->
            val defaultOn = id in setOf("bachs", "expresspay", "moolre_web")
            val enabled = when (id) {
                "korapay_ghs" -> isEnabled("korapay_ghs", false) || isEnabled("korapay", false)
                "korapay_ngn" -> isEnabled("korapay_ngn", false)
                else -> isEnabled(id, defaultOn)
            }
            if (enabled) allGateways[id] else null
        }.ifEmpty {
            listOfNotNull(allGateways["bachs"], allGateways["expresspay"], allGateways["moolre_web"])
        }

        PaymentConfig(
            gateways = enabledList,
            whatsappNumber = map["whatsapp_number"]?.takeIf { it.isNotBlank() } ?: "0500861771",
            supportPhone = map["support_phone_number"]?.takeIf { it.isNotBlank() } ?: "0500861771"
        )
    }

    suspend fun fetchTransactions(): Result<List<TransactionRecord>> = runCatching {
        val session = auth.getValidSession()
        val uid = Uri.encode(session.userId)
        val select = Uri.encode(
            "id,user_id,type,amount,status,deposit_method,paystack_reference,korapay_reference,moolre_reference,manual_reference,client_reference,description,created_at"
        )
        val url = "${session.supabaseUrl}/rest/v1/transactions?user_id=eq.$uid&select=$select&order=created_at.desc&limit=100"
        val res = auth.client.get(url, auth.supabaseHeaders(session))
        if (!res.isSuccessful) {
            throw ApiException(res.code, auth.client.extractErrorMessage(res, "Failed to load transactions"))
        }
        auth.client.parseList<TransactionRecord>(res.body)
    }

    /**
     * Initiates a web checkout session on BoostUp GH's backend and strictly validates
     * the returned HTTPS checkout URL before handing it to the browser launcher.
     */
    suspend fun initiateWebCheckout(
        gateway: PaymentGatewayOption,
        amount: Double,
        email: String?,
        phoneNumber: String?
    ): Result<CheckoutLaunchResult> = runCatching {
        val session = auth.getValidSession()
        if (amount < gateway.minDeposit) {
            throw IllegalArgumentException("Minimum deposit for ${gateway.label} is ${SecurityValidators.formatGhs(gateway.minDeposit)}.")
        }
        if (amount > gateway.maxDeposit) {
            throw IllegalArgumentException("Maximum deposit for ${gateway.label} is ${SecurityValidators.formatGhs(gateway.maxDeposit)}.")
        }

        val normalizedPhone = SecurityValidators.normalizeGhanaPhone(phoneNumber.orEmpty())
        val baseUrl = session.baseUrl

        val (endpoint, payload) = when (gateway.id) {
            "bachs" -> "$baseUrl/api/bachs-init" to JSONObject()
                .put("amount", amount)
                .put("phone_number", normalizedPhone)

            "expresspay" -> "$baseUrl/api/expresspay-init" to JSONObject()
                .put("amount", amount)
                .put("phone_number", normalizedPhone)

            "hubtel" -> "$baseUrl/api/payments/hubtel/initiate" to JSONObject()
                .put("amount", amount)
                .put("description", "BoostUp GH Wallet Top-up")

            "korapay_ghs", "korapay_ngn" -> "$baseUrl/api/payments/korapay/initiate" to JSONObject()
                .put("amount", amount)
                .put("currency", gateway.currency)
                .put("description", "BoostUp GH Wallet Top-up")

            "moolre_web" -> {
                // Step 1: Create secure deposit transaction on backend
                val initRes = auth.client.postJson(
                    url = "$baseUrl/api/initiate-secure-deposit",
                    jsonBody = JSONObject()
                        .put("amount", amount)
                        .put("method", "moolre_web"),
                    headers = auth.vercelHeaders(session)
                )
                if (!initRes.isSuccessful) {
                    throw ApiException(initRes.code, auth.client.extractErrorMessage(initRes, "Deposit initialization failed"))
                }
                val initJson = runCatching { JSONObject(initRes.body) }.getOrNull()
                val txId = initJson?.optJSONObject("transaction")?.optString("id")
                    ?: initJson?.optString("transaction_id")
                    ?: ""
                val externalRef = initJson?.optString("reference")
                    ?.takeIf { it.isNotBlank() }
                    ?: "MOOLRE-${txId.take(12)}"

                "$baseUrl/api/moolre-web-init" to JSONObject()
                    .put("amount", amount)
                    .put("email", email ?: "member@boostupgh.com")
                    .put("externalref", externalRef)
                    .put("transaction_id", txId)
                    .put("redirecturl", "$baseUrl/payment/callback")
            }

            else -> "$baseUrl/api/initiate-secure-deposit" to JSONObject()
                .put("amount", amount)
                .put("method", gateway.id)
        }

        val res = auth.client.postJson(endpoint, payload, auth.vercelHeaders(session))
        if (!res.isSuccessful) {
            throw ApiException(res.code, auth.client.extractErrorMessage(res, "Checkout initialization failed"))
        }
        val obj = runCatching { JSONObject(res.body) }.getOrNull()
            ?: throw ApiException(500, "Unexpected response from payment server.")

        val rawUrl = listOf(
            obj.optString("checkout_url"),
            obj.optString("checkoutUrl"),
            obj.optString("payment_link"),
            obj.optString("authorization_url"),
            obj.optString("url"),
            obj.optJSONObject("data")?.optString("checkout_url"),
            obj.optJSONObject("data")?.optString("checkoutUrl"),
            obj.optJSONObject("data")?.optString("authorization_url")
        ).firstOrNull { !it.isNullOrBlank() && it != "null" }

        val safeUrl = SecurityValidators.validateCheckoutUrl(rawUrl)
            ?: throw ApiException(
                500,
                "Payment server did not return a valid HTTPS checkout link. Open boostupgh.com/dashboard to complete payment."
            )

        CheckoutLaunchResult(
            checkoutUrl = safeUrl,
            reference = obj.optString("reference").takeIf { it.isNotBlank() }
                ?: obj.optString("checkout_id").takeIf { it.isNotBlank() },
            message = "Opening ${gateway.label} secure checkout..."
        )
    }

    suspend fun verifyPendingPayments(): Result<Unit> = runCatching {
        val session = auth.getValidSession()
        auth.client.postJson(
            url = "${session.baseUrl}/api/verify-pending-payments",
            jsonBody = JSONObject(),
            headers = auth.vercelHeaders(session)
        )
    }
}
