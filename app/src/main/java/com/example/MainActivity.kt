package com.example

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.ShoppingBasket
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.ShoppingBasket
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppTab
import com.example.data.DeshiCatalog
import com.example.ui.DeshiViewModel
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.signOutFromGoogle
import com.example.ui.components.DistrictPickerBottomSheet
import com.example.ui.components.FloatingCartBar
import com.example.ui.screens.BazarScreen
import com.example.ui.screens.CartCheckoutSheet
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.NationwideScreen
import com.example.ui.screens.OrdersScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RestaurantDetailScreen
import com.example.ui.theme.DeshiFoodTheme
import com.example.ui.toBanglaNumber
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AuthGatedDeshiFoodRoot()
        }
    }
}

@Composable
private fun AuthGatedDeshiFoodRoot() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        DeshiFoodTheme(darkTheme = false) {
            AuthScreen(
                onAuthSuccess = { currentUser = Firebase.auth.currentUser },
            )
        }
    } else {
        val uid = user.uid
        val context = LocalContext.current
        val application = context.applicationContext as Application
        key(uid) {
            val viewModel: DeshiViewModel = viewModel(
                key = uid,
                factory = remember(uid, application) { DeshiViewModel.Factory(application, uid) },
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            DeshiFoodTheme(darkTheme = uiState.isDarkTheme) {
                DeshiFoodApp(
                    viewModel = viewModel,
                    userDisplayName = user.displayName ?: "",
                    userEmail = user.email ?: "",
                )
            }
        }
    }
}

private data class NavItemSpec(
    val tab: AppTab,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

private val navItems = listOf(
    NavItemSpec(AppTab.HOME, Icons.Filled.Home, Icons.Outlined.Home),
    NavItemSpec(AppTab.NATIONWIDE, Icons.Filled.Public, Icons.Outlined.Public),
    NavItemSpec(AppTab.BAZAR, Icons.Filled.ShoppingBasket, Icons.Outlined.ShoppingBasket),
    NavItemSpec(AppTab.ORDERS, Icons.Filled.ReceiptLong, Icons.Outlined.ReceiptLong),
    NavItemSpec(AppTab.PROFILE, Icons.Filled.Person, Icons.Outlined.Person),
)

@Composable
fun DeshiFoodApp(
    viewModel: DeshiViewModel,
    userDisplayName: String,
    userEmail: String,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val cartItems by viewModel.cartItems.collectAsStateWithLifecycle()
    val orders by viewModel.orders.collectAsStateWithLifecycle()
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()
    val addresses by viewModel.addresses.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val cartCount = cartItems.sumOf { it.quantity }
    val subtotal = cartItems.sumOf { it.price * it.quantity }
    val deliveryFee = viewModel.calculateDeliveryFee(cartItems, uiState)
    val discountAmount = viewModel.calculateDiscount(uiState.appliedVoucher, subtotal)
    val activeOrderCount = orders.count { it.statusStep < 4L }

    if (uiState.currentTab != AppTab.HOME && uiState.selectedRestaurant == null) {
        BackHandler { viewModel.selectTab(AppTab.HOME) }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useRail && uiState.selectedRestaurant == null) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 3.dp,
                        windowInsets = WindowInsets.navigationBars,
                    ) {
                        navItems.forEach { spec ->
                            val selected = uiState.currentTab == spec.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(spec.tab) },
                                icon = {
                                    if (spec.tab == AppTab.ORDERS && activeOrderCount > 0) {
                                        BadgedBox(
                                            badge = {
                                                Badge { Text(activeOrderCount.toBanglaNumber()) }
                                            },
                                        ) {
                                            Icon(
                                                imageVector = if (selected) spec.selectedIcon else spec.unselectedIcon,
                                                contentDescription = spec.tab.labelBn,
                                            )
                                        }
                                    } else {
                                        Icon(
                                            imageVector = if (selected) spec.selectedIcon else spec.unselectedIcon,
                                            contentDescription = spec.tab.labelBn,
                                        )
                                    }
                                },
                                label = {
                                    Text(
                                        text = spec.tab.labelBn,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1,
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                ),
                                modifier = Modifier.testTag("nav_${spec.tab.name.lowercase()}"),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useRail && uiState.selectedRestaurant == null) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight(),
                    ) {
                        Spacer(modifier = Modifier.weight(1f))
                        navItems.forEach { spec ->
                            val selected = uiState.currentTab == spec.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(spec.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) spec.selectedIcon else spec.unselectedIcon,
                                        contentDescription = spec.tab.labelBn,
                                    )
                                },
                                label = { Text(spec.tab.labelBn) },
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }

                Box(
                    contentAlignment = Alignment.TopCenter,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 840.dp),
                    ) {
                        val openRestaurant = uiState.selectedRestaurant
                        if (openRestaurant != null) {
                            RestaurantDetailScreen(
                                restaurant = openRestaurant,
                                district = uiState.selectedDistrict,
                                cartItems = cartItems,
                                isFavorite = favorites.any { it.id == openRestaurant.id },
                                deshiPassActive = uiState.deshiPassActive,
                                onBack = { viewModel.openRestaurant(null) },
                                onToggleFavorite = { viewModel.toggleRestaurantFavorite(openRestaurant, favorites) },
                                onAddItem = { item -> viewModel.addMenuItemToCart(openRestaurant, item) },
                                onDecrementItem = { viewModel.decrementCartItem(it) },
                                onOpenGroupCart = { viewModel.openCartSheet(true) },
                            )
                        } else {
                            when (uiState.currentTab) {
                                AppTab.HOME -> HomeScreen(
                                    selectedDistrict = uiState.selectedDistrict,
                                    areaDetailBn = uiState.areaDetailBn,
                                    searchQuery = uiState.searchQuery,
                                    selectedMood = uiState.selectedMood,
                                    favorites = favorites,
                                    deshiPassActive = uiState.deshiPassActive,
                                    hasCartItems = cartCount > 0,
                                    onSearchChange = viewModel::updateSearch,
                                    onMoodSelect = viewModel::selectMood,
                                    onOpenDistrictPicker = { viewModel.openDistrictPicker(true) },
                                    onNavigateTab = viewModel::selectTab,
                                    onOpenRestaurant = { viewModel.openRestaurant(it) },
                                    onToggleFavorite = { viewModel.toggleRestaurantFavorite(it, favorites) },
                                    onApplyQuickPromo = { viewModel.applyVoucher("DESHI64", maxOf(subtotal, 300)) },
                                    onOpenCartForGroup = {
                                        if (cartCount == 0) {
                                            viewModel.openRestaurant(DeshiCatalog.restaurants.first())
                                        } else {
                                            viewModel.openCartSheet(true)
                                        }
                                    },
                                )

                                AppTab.NATIONWIDE -> NationwideScreen(
                                    selectedDistrict = uiState.selectedDistrict,
                                    selectedDivision = uiState.selectedDivisionFilter,
                                    favorites = favorites,
                                    hasCartItems = cartCount > 0,
                                    onSelectDivision = viewModel::selectDivisionFilter,
                                    onAddHeritage = viewModel::addHeritageToCart,
                                    onToggleFavorite = { viewModel.toggleHeritageFavorite(it, favorites) },
                                    onSwitchDistrict = { viewModel.selectDistrict(it) },
                                    onOpenDistrictPicker = { viewModel.openDistrictPicker(true) },
                                )

                                AppTab.BAZAR -> BazarScreen(
                                    selectedDistrict = uiState.selectedDistrict,
                                    selectedCategory = uiState.selectedBazarCategory,
                                    cartItems = cartItems,
                                    onSelectCategory = viewModel::selectBazarCategory,
                                    onAddProduct = viewModel::addBazarProductToCart,
                                    onDecrementProduct = viewModel::decrementCartItem,
                                )

                                AppTab.ORDERS -> OrdersScreen(
                                    orders = orders,
                                    selectedOrderId = uiState.trackedOrderId,
                                    hasCartItems = cartCount > 0,
                                    onSelectOrder = { viewModel.openOrderTracker(it) },
                                    onAdvanceStatus = viewModel::advanceOrderStatus,
                                    onExploreFood = { viewModel.selectTab(AppTab.HOME) },
                                )

                                AppTab.PROFILE -> ProfileScreen(
                                    userDisplayName = userDisplayName,
                                    userEmail = userEmail,
                                    selectedDistrict = uiState.selectedDistrict,
                                    areaDetailBn = uiState.areaDetailBn,
                                    loyaltyPoints = uiState.loyaltyPoints,
                                    deshiPassActive = uiState.deshiPassActive,
                                    isDarkTheme = uiState.isDarkTheme,
                                    favorites = favorites,
                                    addresses = addresses,
                                    hasCartItems = cartCount > 0,
                                    onToggleDeshiPass = viewModel::activateDeshiPass,
                                    onToggleDarkTheme = viewModel::toggleDarkTheme,
                                    onSaveAddress = viewModel::saveCurrentAddress,
                                    onUseAddress = viewModel::useSavedAddress,
                                    onDeleteAddress = viewModel::deleteAddress,
                                    onOpenDistrictPicker = { viewModel.openDistrictPicker(true) },
                                    onSignOut = {
                                        signOutFromGoogle(
                                            credentialManager = credentialManager,
                                            scope = scope,
                                        )
                                    },
                                )
                            }
                        }

                        if (cartCount > 0 && uiState.currentTab != AppTab.ORDERS) {
                            FloatingCartBar(
                                itemCount = cartCount,
                                totalPrice = (subtotal + deliveryFee - discountAmount).coerceAtLeast(0),
                                onClick = { viewModel.openCartSheet(true) },
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .then(
                                        if (uiState.selectedRestaurant != null) {
                                            Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                                        } else Modifier,
                                    ),
                            )
                        }
                    }
                }
            }
        }

        if (uiState.showDistrictPicker) {
            DistrictPickerBottomSheet(
                selectedDistrict = uiState.selectedDistrict,
                currentAreaDetail = uiState.areaDetailBn,
                onDismiss = { viewModel.openDistrictPicker(false) },
                onSelectDistrict = { district, detail ->
                    viewModel.selectDistrict(district, detail)
                },
            )
        }

        if (uiState.showCartSheet) {
            CartCheckoutSheet(
                uiState = uiState,
                cartItems = cartItems,
                deliveryFee = deliveryFee,
                discountAmount = discountAmount,
                onDismiss = { viewModel.openCartSheet(false) },
                onIncrement = viewModel::incrementCartItem,
                onDecrement = viewModel::decrementCartItem,
                onRemove = viewModel::removeCartItem,
                onOpenDistrictPicker = {
                    viewModel.openCartSheet(false)
                    viewModel.openDistrictPicker(true)
                },
                onSetDeliveryMode = viewModel::setDeliveryMode,
                onSetScheduleSlot = viewModel::setScheduleSlot,
                onSetPaymentMethod = viewModel::setPaymentMethod,
                onSetGroupCount = viewModel::setGroupSplitCount,
                onAddGroupMember = viewModel::addGroupMember,
                onApplyVoucher = viewModel::applyVoucher,
                onClearVoucher = viewModel::clearVoucher,
                onPlaceOrder = viewModel::placeCurrentOrder,
            )
        }
    }
}
