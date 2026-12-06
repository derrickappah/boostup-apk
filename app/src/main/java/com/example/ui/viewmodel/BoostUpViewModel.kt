package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.SessionStore
import com.example.data.local.StoredSession
import com.example.data.model.AdminDashboardStats
import com.example.data.model.CheckoutLaunchResult
import com.example.data.model.FaqItem
import com.example.data.model.MassOrderExecutionResult
import com.example.data.model.MassOrderParsedLine
import com.example.data.model.OrderRecord
import com.example.data.model.PaymentConfig
import com.example.data.model.PaymentGatewayOption
import com.example.data.model.PromoPackage
import com.example.data.model.SmmService
import com.example.data.model.SupportConversation
import com.example.data.model.SupportMessage
import com.example.data.model.SupportTicket
import com.example.data.model.ThemeMode
import com.example.data.model.TransactionRecord
import com.example.data.model.UserProfile
import com.example.data.network.BoostUpNetworkClient
import com.example.data.repository.BoostUpAuthRepository
import com.example.data.repository.BoostUpOrderWalletRepository
import com.example.data.repository.BoostUpSupportAdminRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BoostUpUiState(
    val isBootstrapping: Boolean = true,
    val session: StoredSession = StoredSession(),
    val configConnected: Boolean = false,
    val configError: String? = null,
    val isAuthBusy: Boolean = false,
    val authError: String? = null,
    val profile: UserProfile? = null,

    // Services & Promo Packages
    val isLoadingCatalog: Boolean = false,
    val services: List<SmmService> = emptyList(),
    val promoPackages: List<PromoPackage> = emptyList(),
    val catalogError: String? = null,
    val isSubmittingOrder: Boolean = false,
    val massOrderResults: List<MassOrderExecutionResult> = emptyList(),

    // Orders History
    val isLoadingOrders: Boolean = false,
    val isSyncingOrders: Boolean = false,
    val orders: List<OrderRecord> = emptyList(),
    val ordersError: String? = null,
    val activeOrderActionId: String? = null,

    // Wallet & Transactions
    val isLoadingWallet: Boolean = false,
    val isLaunchingCheckout: Boolean = false,
    val paymentConfig: PaymentConfig = PaymentConfig(emptyList()),
    val transactions: List<TransactionRecord> = emptyList(),
    val walletError: String? = null,

    // Support & FAQs
    val isLoadingSupport: Boolean = false,
    val isSendingMessage: Boolean = false,
    val conversation: SupportConversation? = null,
    val messages: List<SupportMessage> = emptyList(),
    val tickets: List<SupportTicket> = emptyList(),
    val faqs: List<FaqItem> = emptyList(),
    val supportError: String? = null,

    // Admin Console
    val isLoadingAdmin: Boolean = false,
    val adminStats: AdminDashboardStats = AdminDashboardStats(),
    val adminOrders: List<OrderRecord> = emptyList(),
    val pendingDeposits: List<TransactionRecord> = emptyList(),
    val adminServices: List<SmmService> = emptyList(),
    val adminUsers: List<UserProfile> = emptyList(),
    val adminError: String? = null,
    val adminDaysFilter: Int? = 7
) {
    val isSignedIn: Boolean
        get() = session.isSignedIn && profile != null

    val isAdmin: Boolean
        get() = profile?.isAdmin == true
}

class BoostUpViewModel(application: Application) : AndroidViewModel(application) {

    private val sessionStore = SessionStore(application.applicationContext)
    private val networkClient = BoostUpNetworkClient()
    private val authRepo = BoostUpAuthRepository(sessionStore, networkClient)
    private val orderWalletRepo = BoostUpOrderWalletRepository(authRepo)
    private val supportAdminRepo = BoostUpSupportAdminRepository(authRepo)

    private val _uiState = MutableStateFlow(BoostUpUiState())
    val uiState: StateFlow<BoostUpUiState> = _uiState.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    private val _checkoutEvents = MutableSharedFlow<CheckoutLaunchResult>(extraBufferCapacity = 4)
    val checkoutEvents: SharedFlow<CheckoutLaunchResult> = _checkoutEvents.asSharedFlow()

    private var awaitingPaymentReturn = false

    init {
        viewModelScope.launch {
            sessionStore.sessionFlow.collect { stored ->
                _uiState.update { it.copy(session = stored) }
            }
        }
        bootstrap()
    }

    fun bootstrap() {
        viewModelScope.launch {
            _uiState.update { it.copy(isBootstrapping = true, configError = null) }
            val cfgResult = authRepo.ensureConfig()
            if (cfgResult.isFailure) {
                _uiState.update {
                    it.copy(
                        isBootstrapping = false,
                        configConnected = false,
                        configError = cfgResult.exceptionOrNull()?.message
                            ?: "Unable to connect to server."
                    )
                }
                return@launch
            }
            val stored = cfgResult.getOrThrow()
            _uiState.update { it.copy(configConnected = true, session = stored) }

            if (stored.isSignedIn) {
                val profRes = authRepo.fetchProfile()
                if (profRes.isSuccess) {
                    val profile = profRes.getOrThrow()
                    _uiState.update { it.copy(profile = profile, isBootstrapping = false) }
                    refreshAllSignedInData(profile)
                } else {
                    _uiState.update { it.copy(profile = null, isBootstrapping = false) }
                }
            } else {
                _uiState.update { it.copy(isBootstrapping = false) }
            }
        }
    }

    fun cycleThemeMode() {
        viewModelScope.launch {
            val next = when (_uiState.value.session.themeMode) {
                ThemeMode.SYSTEM -> ThemeMode.DARK
                ThemeMode.DARK -> ThemeMode.LIGHT
                ThemeMode.LIGHT -> ThemeMode.SYSTEM
            }
            sessionStore.setThemeMode(next)
        }
    }

    fun updateServerUrl(newUrl: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isAuthBusy = true, authError = null, configError = null) }
            val res = authRepo.updateBaseUrl(newUrl)
            res.onSuccess { updated ->
                _uiState.update {
                    it.copy(
                        isAuthBusy = false,
                        session = updated,
                        configConnected = true,
                        configError = null
                    )
                }
                emitToast("Connected to ${updated.baseUrl}")
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isAuthBusy = false,
                        configConnected = false,
                        configError = err.message ?: "Could not connect to server"
                    )
                }
            }
        }
    }

    fun signInWithPhone(phone: String, password: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isAuthBusy = true, authError = null) }
            authRepo.loginWithPhone(phone, password)
                .onSuccess { profile ->
                    _uiState.update { it.copy(isAuthBusy = false, profile = profile, authError = null) }
                    emitToast("Welcome back, ${profile.displayName}!")
                    refreshAllSignedInData(profile)
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isAuthBusy = false, authError = err.message ?: "Sign-in failed") }
                }
        }
    }

    fun signInWithEmail(email: String, password: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isAuthBusy = true, authError = null) }
            authRepo.loginWithEmail(email, password)
                .onSuccess { profile ->
                    _uiState.update { it.copy(isAuthBusy = false, profile = profile, authError = null) }
                    emitToast("Welcome back, ${profile.displayName}!")
                    refreshAllSignedInData(profile)
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isAuthBusy = false, authError = err.message ?: "Sign-in failed") }
                }
        }
    }

    fun register(name: String, email: String, phone: String, password: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isAuthBusy = true, authError = null) }
            authRepo.registerAccount(name, email, phone, password)
                .onSuccess { msg ->
                    emitToast(msg)
                    val stored = sessionStore.current()
                    if (stored.isSignedIn) {
                        val profile = authRepo.fetchProfile().getOrNull()
                        _uiState.update { it.copy(isAuthBusy = false, profile = profile) }
                        if (profile != null) refreshAllSignedInData(profile)
                    } else {
                        _uiState.update { it.copy(isAuthBusy = false) }
                    }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isAuthBusy = false, authError = err.message ?: "Registration failed") }
                }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            authRepo.logout()
            _uiState.update {
                BoostUpUiState(
                    isBootstrapping = false,
                    session = sessionStore.current(),
                    configConnected = it.configConnected
                )
            }
            emitToast("Signed out safely.")
        }
    }

    fun onAppResumed() {
        if (!_uiState.value.isSignedIn) return
        if (awaitingPaymentReturn) {
            awaitingPaymentReturn = false
            viewModelScope.launch {
                orderWalletRepo.verifyPendingPayments()
                refreshProfileAndWallet()
                emitToast("Wallet balance synced.")
            }
        }
    }

    fun refreshAllSignedInData(profile: UserProfile? = _uiState.value.profile) {
        viewModelScope.launch {
            val isSeller = profile?.isSeller == true
            val isAdmin = profile?.isAdmin == true
            val catalogJob = async { loadCatalogInternal(isSeller) }
            val ordersJob = async { loadOrdersInternal() }
            val walletJob = async { loadWalletInternal() }
            val supportJob = async { loadSupportInternal() }
            catalogJob.await()
            ordersJob.await()
            walletJob.await()
            supportJob.await()
            if (isAdmin) {
                loadAdminData(_uiState.value.adminDaysFilter)
            }
        }
    }

    fun refreshProfileAndWallet() {
        viewModelScope.launch {
            authRepo.fetchProfile().onSuccess { p ->
                _uiState.update { it.copy(profile = p) }
            }
            loadWalletInternal()
        }
    }

    fun refreshCatalog() {
        viewModelScope.launch {
            loadCatalogInternal(_uiState.value.profile?.isSeller == true)
        }
    }

    private suspend fun loadCatalogInternal(isSellerOrAdmin: Boolean) {
        _uiState.update { it.copy(isLoadingCatalog = true, catalogError = null) }
        val servicesRes = orderWalletRepo.fetchServices(isSellerOrAdmin)
        val promosRes = orderWalletRepo.fetchPromoPackages()
        _uiState.update { state ->
            state.copy(
                isLoadingCatalog = false,
                services = servicesRes.getOrElse { state.services },
                promoPackages = promosRes.getOrElse { state.promoPackages },
                catalogError = servicesRes.exceptionOrNull()?.message
            )
        }
    }

    fun placeSingleOrder(
        service: SmmService,
        link: String,
        quantity: Int,
        comments: String?,
        dripFeedEnabled: Boolean,
        dripRuns: Int,
        dripIntervalMin: Int,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmittingOrder = true) }
            orderWalletRepo.placeSingleOrder(
                service = service,
                rawLink = link,
                quantity = quantity,
                comments = comments,
                dripFeedEnabled = dripFeedEnabled,
                dripRuns = dripRuns,
                dripIntervalMinutes = dripIntervalMin
            ).onSuccess { msg ->
                _uiState.update { it.copy(isSubmittingOrder = false) }
                emitToast(msg)
                onSuccess()
                refreshProfileAndOrders()
            }.onFailure { err ->
                _uiState.update { it.copy(isSubmittingOrder = false) }
                emitToast(err.message ?: "Failed to place order")
            }
        }
    }

    fun placePromoOrder(promo: PromoPackage, link: String, quantity: Int, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmittingOrder = true) }
            orderWalletRepo.placePromoPackageOrder(promo, link, quantity)
                .onSuccess { msg ->
                    _uiState.update { it.copy(isSubmittingOrder = false) }
                    emitToast(msg)
                    onSuccess()
                    refreshProfileAndOrders()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isSubmittingOrder = false) }
                    emitToast(err.message ?: "Promo package order failed")
                }
        }
    }

    fun submitMassOrders(lines: List<MassOrderParsedLine>) {
        val valid = lines.filter { it.error == null && it.matchedService != null }
        if (valid.isEmpty()) {
            emitToast("Fix line errors before submitting.")
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmittingOrder = true, massOrderResults = emptyList()) }
            val results = orderWalletRepo.submitMassOrders(valid)
            val okCount = results.count { it.success }
            _uiState.update { it.copy(isSubmittingOrder = false, massOrderResults = results) }
            emitToast("Mass order completed: $okCount/${results.size} placed.")
            refreshProfileAndOrders()
        }
    }

    private fun refreshProfileAndOrders() {
        viewModelScope.launch {
            authRepo.fetchProfile().onSuccess { p -> _uiState.update { it.copy(profile = p) } }
            loadOrdersInternal()
            loadWalletInternal()
        }
    }

    fun refreshOrders(syncWithProviders: Boolean = false) {
        viewModelScope.launch {
            if (syncWithProviders) {
                _uiState.update { it.copy(isSyncingOrders = true) }
                val activeIds = _uiState.value.orders
                    .filter { it.status.lowercase() !in setOf("completed", "canceled", "cancelled", "refunded") }
                    .map { it.id }
                orderWalletRepo.syncOrdersStatus(activeIds)
                    .onSuccess { emitToast(it) }
                    .onFailure { emitToast(it.message ?: "Sync failed") }
                _uiState.update { it.copy(isSyncingOrders = false) }
                authRepo.fetchProfile().onSuccess { p -> _uiState.update { it.copy(profile = p) } }
            }
            loadOrdersInternal()
        }
    }

    private suspend fun loadOrdersInternal() {
        _uiState.update { it.copy(isLoadingOrders = true, ordersError = null) }
        val res = orderWalletRepo.fetchMyOrders()
        _uiState.update { state ->
            state.copy(
                isLoadingOrders = false,
                orders = res.getOrElse { state.orders },
                ordersError = res.exceptionOrNull()?.message
            )
        }
    }

    fun cancelOrder(orderId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(activeOrderActionId = orderId) }
            orderWalletRepo.cancelOrder(orderId)
                .onSuccess { msg ->
                    emitToast(msg)
                    loadOrdersInternal()
                    authRepo.fetchProfile().onSuccess { p -> _uiState.update { it.copy(profile = p) } }
                }
                .onFailure { err ->
                    emitToast(err.message ?: "Could not cancel order")
                }
            _uiState.update { it.copy(activeOrderActionId = null) }
        }
    }

    fun requestOrderRefill(order: OrderRecord) {
        viewModelScope.launch {
            _uiState.update { it.copy(activeOrderActionId = order.id) }
            supportAdminRepo.createSupportTicket(
                category = "order_issue",
                subcategory = "refill_request",
                orderId = order.id,
                message = "Refill request for ${order.displayTitle} (Order #${order.id.take(8)}, Link: ${order.link})."
            ).onSuccess {
                emitToast("Refill ticket submitted for Order #${order.id.take(8)}.")
                loadSupportInternal()
            }.onFailure { err ->
                emitToast(err.message ?: "Could not submit refill request")
            }
            _uiState.update { it.copy(activeOrderActionId = null) }
        }
    }

    private suspend fun loadWalletInternal() {
        _uiState.update { it.copy(isLoadingWallet = true, walletError = null) }
        val cfgRes = orderWalletRepo.fetchPaymentConfig()
        val txRes = orderWalletRepo.fetchTransactions()
        _uiState.update { state ->
            state.copy(
                isLoadingWallet = false,
                paymentConfig = cfgRes.getOrElse { state.paymentConfig },
                transactions = txRes.getOrElse { state.transactions },
                walletError = txRes.exceptionOrNull()?.message
            )
        }
    }

    fun startWebCheckout(gateway: PaymentGatewayOption, amount: Double) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLaunchingCheckout = true) }
            val profile = _uiState.value.profile
            orderWalletRepo.initiateWebCheckout(
                gateway = gateway,
                amount = amount,
                email = profile?.email,
                phoneNumber = profile?.phoneNumber
            ).onSuccess { launch ->
                awaitingPaymentReturn = true
                _uiState.update { it.copy(isLaunchingCheckout = false) }
                _checkoutEvents.tryEmit(launch)
            }.onFailure { err ->
                _uiState.update { it.copy(isLaunchingCheckout = false) }
                emitToast(err.message ?: "Unable to start web checkout")
            }
        }
    }

    fun verifyPendingDepositsNow() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingWallet = true) }
            orderWalletRepo.verifyPendingPayments()
            refreshProfileAndWallet()
            emitToast("Checked pending deposits.")
        }
    }

    // ────────────────────────── SUPPORT ──────────────────────────

    fun refreshSupport() {
        viewModelScope.launch { loadSupportInternal() }
    }

    private suspend fun loadSupportInternal() {
        _uiState.update { it.copy(isLoadingSupport = true, supportError = null) }
        val faqsRes = supportAdminRepo.fetchFaqs()
        val ticketsRes = supportAdminRepo.fetchMyTickets()
        val convRes = supportAdminRepo.getOrCreateConversation()
        val conv = convRes.getOrNull()
        val msgs = if (conv != null) {
            supportAdminRepo.fetchMessages(conv.id).getOrDefault(emptyList())
        } else {
            emptyList()
        }
        _uiState.update { state ->
            state.copy(
                isLoadingSupport = false,
                faqs = faqsRes.getOrElse { state.faqs },
                tickets = ticketsRes.getOrElse { state.tickets },
                conversation = conv ?: state.conversation,
                messages = msgs.ifEmpty { state.messages },
                supportError = convRes.exceptionOrNull()?.message
            )
        }
    }

    fun sendChatMessage(text: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSendingMessage = true) }
            val conv = _uiState.value.conversation
                ?: supportAdminRepo.getOrCreateConversation().getOrNull()
            if (conv == null) {
                _uiState.update { it.copy(isSendingMessage = false) }
                emitToast("Could not connect to support chat.")
                return@launch
            }
            val role = if (_uiState.value.isAdmin) "admin" else "user"
            supportAdminRepo.sendMessage(conv.id, text, role)
                .onSuccess { msg ->
                    _uiState.update { state ->
                        state.copy(
                            isSendingMessage = false,
                            conversation = conv,
                            messages = state.messages + msg
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isSendingMessage = false) }
                    emitToast(err.message ?: "Failed to send message")
                }
        }
    }

    fun createTicket(category: String, subcategory: String, orderId: String?, message: String, onDone: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSendingMessage = true) }
            supportAdminRepo.createSupportTicket(category, subcategory, orderId, message)
                .onSuccess {
                    _uiState.update { it.copy(isSendingMessage = false) }
                    emitToast("Support ticket created.")
                    onDone()
                    loadSupportInternal()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isSendingMessage = false) }
                    emitToast(err.message ?: "Failed to create ticket")
                }
        }
    }

    // ────────────────────────── ADMIN ──────────────────────────

    fun loadAdminData(daysBack: Int? = _uiState.value.adminDaysFilter) {
        if (!_uiState.value.isAdmin) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingAdmin = true, adminError = null, adminDaysFilter = daysBack) }
            val statsJob = async { supportAdminRepo.fetchAdminStats(daysBack) }
            val ordersJob = async { supportAdminRepo.fetchAdminOrders() }
            val depositsJob = async { supportAdminRepo.fetchPendingDeposits() }
            val servicesJob = async { supportAdminRepo.fetchAdminServices() }
            val usersJob = async { supportAdminRepo.fetchAdminUsers() }

            val statsRes = statsJob.await()
            val ordersRes = ordersJob.await()
            val depositsRes = depositsJob.await()
            val servicesRes = servicesJob.await()
            val usersRes = usersJob.await()

            _uiState.update { state ->
                state.copy(
                    isLoadingAdmin = false,
                    adminStats = statsRes.getOrElse { state.adminStats },
                    adminOrders = ordersRes.getOrElse { state.adminOrders },
                    pendingDeposits = depositsRes.getOrElse { state.pendingDeposits },
                    adminServices = servicesRes.getOrElse { state.adminServices },
                    adminUsers = usersRes.getOrElse { state.adminUsers },
                    adminError = statsRes.exceptionOrNull()?.message
                        ?: ordersRes.exceptionOrNull()?.message
                )
            }
        }
    }

    fun adminSearchUsers(query: String) {
        viewModelScope.launch {
            supportAdminRepo.fetchAdminUsers(query)
                .onSuccess { users -> _uiState.update { it.copy(adminUsers = users) } }
                .onFailure { emitToast(it.message ?: "Search failed") }
        }
    }

    fun adminRetryOrder(orderId: String) {
        viewModelScope.launch {
            supportAdminRepo.adminRetryOrder(orderId)
                .onSuccess {
                    emitToast(it)
                    loadAdminData()
                }
                .onFailure { emitToast(it.message ?: "Retry failed") }
        }
    }

    fun adminApproveDeposit(tx: TransactionRecord) {
        viewModelScope.launch {
            supportAdminRepo.approveDeposit(tx)
                .onSuccess {
                    emitToast(it)
                    loadAdminData()
                }
                .onFailure { emitToast(it.message ?: "Approval failed") }
        }
    }

    fun adminRejectDeposit(txId: String) {
        viewModelScope.launch {
            supportAdminRepo.rejectDeposit(txId)
                .onSuccess {
                    emitToast(it)
                    loadAdminData()
                }
                .onFailure { emitToast(it.message ?: "Rejection failed") }
        }
    }

    fun adminUpdateService(serviceId: String, enabled: Boolean, rate: Double, minQty: Int, maxQty: Int) {
        viewModelScope.launch {
            supportAdminRepo.updateService(serviceId, enabled, rate, minQty, maxQty)
                .onSuccess {
                    emitToast(it)
                    loadAdminData()
                    refreshCatalog()
                }
                .onFailure { emitToast(it.message ?: "Update failed") }
        }
    }

    fun adminAdjustUserBalance(userId: String, action: String, amount: Double, reason: String) {
        viewModelScope.launch {
            supportAdminRepo.updateUserBalance(userId, action, amount, reason)
                .onSuccess {
                    emitToast(it)
                    loadAdminData()
                }
                .onFailure { emitToast(it.message ?: "Balance adjustment failed") }
        }
    }

    private fun emitToast(msg: String) {
        _snackbarEvents.tryEmit(msg)
    }
}
