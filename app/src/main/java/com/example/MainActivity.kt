package com.example

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.network.SecurityValidators
import com.example.ui.components.BoostUpLogoMark
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.OrderHubScreen
import com.example.ui.screens.OrdersHistoryScreen
import com.example.ui.screens.SupportScreen
import com.example.ui.screens.WalletScreen
import com.example.ui.theme.BoostUpTheme
import com.example.ui.theme.LocalFintechColors
import com.example.ui.viewmodel.BoostUpViewModel

enum class BoostUpTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("home", "Home", Icons.Filled.Home, Icons.Outlined.Home),
    HISTORY("orders_history", "Orders", Icons.Filled.ReceiptLong, Icons.Outlined.ReceiptLong),
    ORDER("order_hub", "Boost", Icons.Filled.Bolt, Icons.Outlined.Bolt),
    WALLET("wallet", "Wallet", Icons.Filled.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet),
    SUPPORT("support", "Support", Icons.Filled.SupportAgent, Icons.Outlined.SupportAgent),
    ADMIN("admin_console", "Admin", Icons.Filled.AdminPanelSettings, Icons.Outlined.AdminPanelSettings)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: BoostUpViewModel = viewModel()
            BoostUpAppRoot(viewModel = vm)
        }
    }
}

@Composable
fun BoostUpAppRoot(viewModel: BoostUpViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // Automatically re-sync balance & pending deposits after returning from external Web Checkout
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.onAppResumed()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.checkoutEvents.collect { launch ->
            val safeUrl = SecurityValidators.validateCheckoutUrl(launch.checkoutUrl)
            if (safeUrl != null) {
                val opened = runCatching {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl))
                    context.startActivity(intent)
                }.isSuccess
                if (!opened) {
                    snackbarHostState.showSnackbar("No browser available to open secure checkout.")
                }
            } else {
                snackbarHostState.showSnackbar("Blocked invalid checkout URL.")
            }
        }
    }

    BoostUpTheme(themeMode = state.session.themeMode) {
        if (state.isBootstrapping) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    BoostUpLogoMark(size = 64.dp)
                    Spacer(modifier = Modifier.height(20.dp))
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.primary,
                        strokeWidth = 3.dp,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Connecting to BoostUp GH...",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else if (!state.isSignedIn) {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                snackbarHost = {
                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                    )
                },
                contentWindowInsets = WindowInsets(0, 0, 0, 0)
            ) { _ ->
                AuthScreen(
                    state = state,
                    onSignInPhone = viewModel::signInWithPhone,
                    onSignInEmail = viewModel::signInWithEmail,
                    onRegister = viewModel::register,
                    onSaveServerUrl = viewModel::updateServerUrl,
                    onRetryBootstrap = viewModel::bootstrap,
                    onCycleTheme = viewModel::cycleThemeMode
                )
            }
        } else {
            val railTabs = remember(state.isAdmin) {
                if (state.isAdmin) BoostUpTab.entries else BoostUpTab.entries.filter { it != BoostUpTab.ADMIN }
            }
            var currentTab by rememberSaveable { mutableStateOf(BoostUpTab.HOME) }
            var orderInitialPlatform by rememberSaveable { mutableStateOf("All") }
            var orderInitialMode by rememberSaveable { mutableIntStateOf(0) }
            var orderLaunchNonce by rememberSaveable { mutableIntStateOf(0) }

            if (currentTab == BoostUpTab.ADMIN && !state.isAdmin) {
                currentTab = BoostUpTab.HOME
            }

            fun openOrderComposer(platform: String = "All", mode: Int = 0) {
                orderInitialPlatform = platform
                orderInitialMode = mode
                orderLaunchNonce += 1
                currentTab = BoostUpTab.ORDER
            }

            // BackHandler returns secondary screens to Home before exiting
            BackHandler(enabled = currentTab != BoostUpTab.HOME) {
                currentTab = BoostUpTab.HOME
            }

            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useNavigationRail = maxWidth >= 600.dp

                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                ) {
                    if (useNavigationRail) {
                        NavigationRail(
                            modifier = Modifier
                                .fillMaxHeight()
                                .windowInsetsPadding(WindowInsets.statusBars)
                                .windowInsetsPadding(WindowInsets.navigationBars),
                            containerColor = MaterialTheme.colorScheme.surface
                        ) {
                            Spacer(modifier = Modifier.height(12.dp))
                            BoostUpLogoMark(size = 42.dp)
                            Spacer(modifier = Modifier.height(16.dp))
                            railTabs.forEach { tab ->
                                val selected = currentTab == tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = {
                                        if (tab == BoostUpTab.ORDER) {
                                            openOrderComposer("All", 0)
                                        } else {
                                            currentTab = tab
                                        }
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label) },
                                    modifier = Modifier.testTag("nav_${tab.route}")
                                )
                            }
                        }
                    }

                    Scaffold(
                        modifier = Modifier.weight(1f),
                        containerColor = MaterialTheme.colorScheme.background,
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        contentWindowInsets = WindowInsets.statusBars,
                        bottomBar = {
                            if (!useNavigationRail) {
                                LoopBottomDock(
                                    currentTab = currentTab,
                                    onSelectTab = { tab ->
                                        if (tab == BoostUpTab.ORDER) {
                                            openOrderComposer("All", 0)
                                        } else {
                                            currentTab = tab
                                        }
                                    }
                                )
                            }
                        }
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            when (currentTab) {
                                BoostUpTab.HOME -> HomeDashboardScreen(
                                    state = state,
                                    onOpenOrderFlow = { platform, mode ->
                                        openOrderComposer(platform, mode)
                                    },
                                    onOpenWallet = { currentTab = BoostUpTab.WALLET },
                                    onOpenHistory = { currentTab = BoostUpTab.HISTORY },
                                    onOpenAdmin = {
                                        if (state.isAdmin) {
                                            viewModel.loadAdminData(state.adminDaysFilter)
                                            currentTab = BoostUpTab.ADMIN
                                        }
                                    },
                                    onSyncAll = {
                                        viewModel.refreshProfileAndWallet()
                                        viewModel.refreshOrders(true)
                                        viewModel.refreshCatalog()
                                    },
                                    onCycleTheme = viewModel::cycleThemeMode,
                                    onSignOut = viewModel::signOut
                                )

                                BoostUpTab.ORDER -> key(orderLaunchNonce) {
                                    OrderHubScreen(
                                        state = state,
                                        initialPlatform = orderInitialPlatform,
                                        initialMode = orderInitialMode,
                                        onBackToHome = { currentTab = BoostUpTab.HOME },
                                        onNavigateToWallet = { currentTab = BoostUpTab.WALLET },
                                        onRefreshCatalog = viewModel::refreshCatalog,
                                        onPlaceSingleOrder = viewModel::placeSingleOrder,
                                        onPlacePromoOrder = viewModel::placePromoOrder,
                                        onSubmitMassOrders = viewModel::submitMassOrders
                                    )
                                }

                                BoostUpTab.HISTORY -> OrdersHistoryScreen(
                                    state = state,
                                    onRefreshOrders = viewModel::refreshOrders,
                                    onCancelOrder = viewModel::cancelOrder,
                                    onRequestRefill = viewModel::requestOrderRefill,
                                    onNavigateToOrder = { openOrderComposer("All", 0) }
                                )

                                BoostUpTab.WALLET -> WalletScreen(
                                    state = state,
                                    onRefreshWallet = viewModel::refreshProfileAndWallet,
                                    onVerifyPending = viewModel::verifyPendingDepositsNow,
                                    onLaunchCheckout = viewModel::startWebCheckout
                                )

                                BoostUpTab.SUPPORT -> SupportScreen(
                                    state = state,
                                    onRefreshSupport = viewModel::refreshSupport,
                                    onSendChatMessage = viewModel::sendChatMessage,
                                    onCreateTicket = viewModel::createTicket
                                )

                                BoostUpTab.ADMIN -> AdminDashboardScreen(
                                    state = state,
                                    onBackToHome = { currentTab = BoostUpTab.HOME },
                                    onLoadAdmin = viewModel::loadAdminData,
                                    onRetryOrder = viewModel::adminRetryOrder,
                                    onCancelOrder = viewModel::cancelOrder,
                                    onApproveDeposit = viewModel::adminApproveDeposit,
                                    onRejectDeposit = viewModel::adminRejectDeposit,
                                    onUpdateService = viewModel::adminUpdateService,
                                    onSearchUsers = viewModel::adminSearchUsers,
                                    onAdjustUserBalance = viewModel::adminAdjustUserBalance
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Slim pure-white bottom navigation dock with centered electric-violet Quick-Order action button,
 * directly modeled on Row 3 Col 2 of the attached Loop design sheet.
 */
@Composable
private fun LoopBottomDock(
    currentTab: BoostUpTab,
    onSelectTab: (BoostUpTab) -> Unit
) {
    val semantics = LocalFintechColors.current
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 18.dp,
                ambientColor = Color(0x146C4DF6),
                spotColor = Color(0x1C6C4DF6)
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            HorizontalDivider(color = semantics.divider, thickness = 1.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp)
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                DockTabItem(
                    tab = BoostUpTab.HOME,
                    selected = currentTab == BoostUpTab.HOME,
                    onClick = { onSelectTab(BoostUpTab.HOME) },
                    modifier = Modifier.weight(1f)
                )
                DockTabItem(
                    tab = BoostUpTab.HISTORY,
                    selected = currentTab == BoostUpTab.HISTORY,
                    onClick = { onSelectTab(BoostUpTab.HISTORY) },
                    modifier = Modifier.weight(1f)
                )

                // Centered Electric-Violet Quick-Order Action Button
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    val isOrderSelected = currentTab == BoostUpTab.ORDER
                    Surface(
                        onClick = { onSelectTab(BoostUpTab.ORDER) },
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .size(50.dp)
                            .shadow(
                                elevation = if (isOrderSelected) 12.dp else 8.dp,
                                shape = RoundedCornerShape(16.dp),
                                ambientColor = MaterialTheme.colorScheme.primary,
                                spotColor = MaterialTheme.colorScheme.primary
                            )
                            .testTag("nav_${BoostUpTab.ORDER.route}")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Bolt,
                                contentDescription = "New Boost Order",
                                tint = Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }

                DockTabItem(
                    tab = BoostUpTab.WALLET,
                    selected = currentTab == BoostUpTab.WALLET,
                    onClick = { onSelectTab(BoostUpTab.WALLET) },
                    modifier = Modifier.weight(1f)
                )
                DockTabItem(
                    tab = BoostUpTab.SUPPORT,
                    selected = currentTab == BoostUpTab.SUPPORT,
                    onClick = { onSelectTab(BoostUpTab.SUPPORT) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun DockTabItem(
    tab: BoostUpTab,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeColor = MaterialTheme.colorScheme.primary
    val inactiveColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f)
    Column(
        modifier = modifier
            .height(56.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(
                role = Role.Tab,
                onClick = onClick
            )
            .testTag("nav_${tab.route}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
            contentDescription = tab.label,
            tint = if (selected) activeColor else inactiveColor,
            modifier = Modifier.size(23.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = tab.label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = if (selected) activeColor else inactiveColor,
            maxLines = 1
        )
    }
}
