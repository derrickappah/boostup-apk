package com.example.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

enum class ThemeMode { SYSTEM, LIGHT, DARK }

sealed interface UiState<out T> {
    data object Idle : UiState<Nothing>
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@JsonClass(generateAdapter = true)
data class PublicConfigResponse(
    val supabase: SupabasePublicConfig? = null
)

@JsonClass(generateAdapter = true)
data class SupabasePublicConfig(
    val url: String? = null,
    val anonKey: String? = null
)

@JsonClass(generateAdapter = true)
data class SupabaseAuthUser(
    val id: String = "",
    val email: String? = null
)

@JsonClass(generateAdapter = true)
data class SupabaseSessionDto(
    @Json(name = "access_token") val accessToken: String? = null,
    @Json(name = "refresh_token") val refreshToken: String? = null,
    @Json(name = "expires_at") val expiresAt: Long? = null,
    @Json(name = "expires_in") val expiresIn: Long? = null,
    val user: SupabaseAuthUser? = null
)

@JsonClass(generateAdapter = true)
data class PhoneLoginResponse(
    val success: Boolean? = null,
    val session: SupabaseSessionDto? = null,
    val user: SupabaseAuthUser? = null,
    val error: String? = null,
    val message: String? = null
)

@JsonClass(generateAdapter = true)
data class UserProfile(
    val id: String = "",
    val email: String? = null,
    val name: String? = null,
    val balance: Double = 0.0,
    val role: String = "user",
    @Json(name = "phone_number") val phoneNumber: String? = null,
    @Json(name = "created_at") val createdAt: String? = null
) {
    val isAdmin: Boolean
        get() = role.equals("admin", ignoreCase = true) ||
            role.equals("super_admin", ignoreCase = true)

    val isSeller: Boolean
        get() = isAdmin || role.equals("seller", ignoreCase = true)

    val displayName: String
        get() = name?.takeIf { it.isNotBlank() }
            ?: email?.substringBefore("@")
            ?: phoneNumber
            ?: "Member"
}

@JsonClass(generateAdapter = true)
data class SmmService(
    val id: String = "",
    @Json(name = "api_service_id") val apiServiceId: String? = null,
    val name: String = "",
    val description: String? = null,
    val platform: String = "Other",
    val rate: Double = 0.0,
    @Json(name = "rate_unit") val rateUnit: Int? = 1000,
    @Json(name = "min_quantity") val minQuantity: Int = 10,
    @Json(name = "max_quantity") val maxQuantity: Int = 100000,
    @Json(name = "service_type") val serviceType: String? = null,
    val enabled: Boolean = true,
    @Json(name = "refill_enabled") val refillEnabled: Boolean? = false,
    @Json(name = "cancel_enabled") val cancelEnabled: Boolean? = false,
    @Json(name = "is_combo") val isCombo: Boolean? = false,
    @Json(name = "seller_only") val sellerOnly: Boolean? = false,
    @Json(name = "display_order") val displayOrder: Int? = null
) {
    val effectiveRateUnit: Int
        get() = (rateUnit ?: 1000).coerceAtLeast(1)

    val requiresComments: Boolean
        get() = serviceType?.contains("comment", ignoreCase = true) == true ||
            name.contains("custom comment", ignoreCase = true)

    fun calculateCost(quantity: Int, runs: Int = 1): Double {
        if (quantity <= 0 || runs <= 0) return 0.0
        return (quantity.toDouble() * runs.toDouble() / effectiveRateUnit.toDouble()) * rate
    }
}

@JsonClass(generateAdapter = true)
data class PromoPackage(
    val id: String = "",
    val name: String = "",
    val description: String? = null,
    val platform: String? = "Promo",
    val price: Double = 0.0,
    val quantity: Int? = null,
    @Json(name = "min_quantity") val minQuantity: Int? = null,
    @Json(name = "max_quantity") val maxQuantity: Int? = null,
    val enabled: Boolean = true
)

@JsonClass(generateAdapter = true)
data class OrderServiceRef(
    val id: String? = null,
    val name: String? = null,
    val platform: String? = null,
    @Json(name = "refill_enabled") val refillEnabled: Boolean? = null,
    @Json(name = "cancel_enabled") val cancelEnabled: Boolean? = null
)

@JsonClass(generateAdapter = true)
data class OrderPackageRef(
    val id: String? = null,
    val name: String? = null,
    val platform: String? = null
)

@JsonClass(generateAdapter = true)
data class OrderUserRef(
    val id: String? = null,
    val name: String? = null,
    val email: String? = null,
    @Json(name = "phone_number") val phoneNumber: String? = null
)

@JsonClass(generateAdapter = true)
data class OrderRecord(
    val id: String = "",
    @Json(name = "user_id") val userId: String? = null,
    @Json(name = "service_id") val serviceId: String? = null,
    @Json(name = "promotion_package_id") val promotionPackageId: String? = null,
    val link: String = "",
    val quantity: Int = 0,
    @Json(name = "total_cost") val totalCost: Double = 0.0,
    val status: String = "pending",
    @Json(name = "start_count") val startCount: Int? = null,
    val remains: Int? = null,
    @Json(name = "refund_status") val refundStatus: String? = null,
    @Json(name = "created_at") val createdAt: String? = null,
    val services: OrderServiceRef? = null,
    @Json(name = "promotion_packages") val promotionPackages: OrderPackageRef? = null,
    val profiles: OrderUserRef? = null
) {
    val displayTitle: String
        get() = services?.name
            ?: promotionPackages?.name
            ?: "Order #${id.take(8)}"

    val displayPlatform: String
        get() = services?.platform
            ?: promotionPackages?.platform
            ?: "SMM"

    val canCancel: Boolean
        get() = status.lowercase().trim() in setOf("pending", "processing", "in progress")

    val canRefill: Boolean
        get() = (services?.refillEnabled == true) ||
            status.lowercase().trim() in setOf("completed", "partial")
}

@JsonClass(generateAdapter = true)
data class TransactionRecord(
    val id: String = "",
    @Json(name = "user_id") val userId: String? = null,
    val type: String = "deposit",
    val amount: Double = 0.0,
    val status: String = "pending",
    @Json(name = "deposit_method") val depositMethod: String? = null,
    @Json(name = "paystack_reference") val paystackReference: String? = null,
    @Json(name = "korapay_reference") val korapayReference: String? = null,
    @Json(name = "moolre_reference") val moolreReference: String? = null,
    @Json(name = "manual_reference") val manualReference: String? = null,
    @Json(name = "client_reference") val clientReference: String? = null,
    val description: String? = null,
    @Json(name = "created_at") val createdAt: String? = null,
    val profiles: OrderUserRef? = null
) {
    val referenceCode: String
        get() = listOfNotNull(
            clientReference,
            moolreReference,
            korapayReference,
            paystackReference,
            manualReference
        ).firstOrNull { it.isNotBlank() } ?: id.take(10)

    val isCredit: Boolean
        get() = type.lowercase() in setOf("deposit", "refund", "credit", "bonus", "referral")
}

@JsonClass(generateAdapter = true)
data class AppSettingRow(
    val key: String = "",
    val value: String? = null
)

data class PaymentGatewayOption(
    val id: String,
    val label: String,
    val subtitle: String,
    val minDeposit: Double,
    val maxDeposit: Double,
    val currency: String = "GHS",
    val convenienceFeeNote: String? = null
)

data class PaymentConfig(
    val gateways: List<PaymentGatewayOption>,
    val whatsappNumber: String = "0500861771",
    val supportPhone: String = "0500861771"
)

data class CheckoutLaunchResult(
    val checkoutUrl: String,
    val reference: String? = null,
    val message: String? = null
)

@JsonClass(generateAdapter = true)
data class FaqItem(
    val id: String = "",
    val question: String = "",
    val answer: String = "",
    val order: Int? = 0
)

@JsonClass(generateAdapter = true)
data class SupportConversation(
    val id: String = "",
    @Json(name = "user_id") val userId: String = "",
    val status: String = "open",
    val subject: String? = null,
    val priority: String? = "normal",
    @Json(name = "created_at") val createdAt: String? = null,
    @Json(name = "last_message_at") val lastMessageAt: String? = null
)

@JsonClass(generateAdapter = true)
data class SupportTicket(
    val id: String = "",
    @Json(name = "user_id") val userId: String = "",
    val category: String = "general",
    val subcategory: String? = null,
    @Json(name = "order_id") val orderId: String? = null,
    val status: String = "open",
    @Json(name = "created_at") val createdAt: String? = null,
    @Json(name = "updated_at") val updatedAt: String? = null
)

@JsonClass(generateAdapter = true)
data class SupportMessage(
    val id: String = "",
    @Json(name = "conversation_id") val conversationId: String? = null,
    @Json(name = "ticket_id") val ticketId: String? = null,
    @Json(name = "sender_id") val senderId: String? = null,
    @Json(name = "sender_role") val senderRole: String = "user",
    val content: String = "",
    @Json(name = "created_at") val createdAt: String? = null
)

data class AdminDashboardStats(
    val totalRevenue: Double = 0.0,
    val totalDeposits: Double = 0.0,
    val totalOrders: Int = 0,
    val pendingOrders: Int = 0,
    val completedOrders: Int = 0,
    val totalUsers: Int = 0,
    val activeUsers: Int = 0,
    val openTickets: Int = 0
)

data class MassOrderParsedLine(
    val lineNumber: Int,
    val raw: String,
    val serviceIdQuery: String,
    val matchedService: SmmService?,
    val link: String,
    val quantity: Int,
    val estimatedCost: Double,
    val error: String?
)

data class MassOrderExecutionResult(
    val lineNumber: Int,
    val serviceName: String,
    val success: Boolean,
    val message: String
)
