package com.example.ui

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AppTab
import com.example.data.BangladeshDistricts
import com.example.data.BazarProduct
import com.example.data.CartItemEntity
import com.example.data.CloudAddress
import com.example.data.CloudFavorite
import com.example.data.CloudOrder
import com.example.data.CloudSyncRepository
import com.example.data.CravingMood
import com.example.data.DeliveryMode
import com.example.data.DeshiCatalog
import com.example.data.DeshiDatabase
import com.example.data.DeshiRepository
import com.example.data.DistrictInfo
import com.example.data.Division
import com.example.data.DrawableKeys
import com.example.data.HeritageFood
import com.example.data.MenuItem
import com.example.data.PaymentMethod
import com.example.data.PromoVoucher
import com.example.data.Restaurant
import com.example.data.UserPreferences
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DeshiUiState(
    val currentTab: AppTab = AppTab.HOME,
    val selectedDistrict: DistrictInfo = BangladeshDistricts.defaultDistrict,
    val areaDetailBn: String = "ধানমন্ডি ২৭, ঢাকা",
    val searchQuery: String = "",
    val selectedMood: CravingMood = CravingMood.ALL,
    val selectedDivisionFilter: Division? = null,
    val selectedBazarCategory: String = "all",
    val showDistrictPicker: Boolean = false,
    val showCartSheet: Boolean = false,
    val selectedRestaurant: Restaurant? = null,
    val trackedOrderId: String? = null,
    val deliveryMode: DeliveryMode = DeliveryMode.EXPRESS,
    val paymentMethod: PaymentMethod = PaymentMethod.BKASH,
    val scheduleSlotBn: String = "এখনই ডেলিভারি (Instant)",
    val groupSplitCount: Int = 1,
    val groupMembers: List<String> = listOf("আপনি"),
    val appliedVoucher: PromoVoucher? = null,
    val isDarkTheme: Boolean = false,
    val deshiPassActive: Boolean = false,
    val loyaltyPoints: Int = 240,
    val prefsExistInCloud: Boolean = false,
    val cloudErrorMessage: String? = null,
)

class DeshiViewModel(
    private val userId: String,
    private val localRepo: DeshiRepository,
    private val cloudRepo: CloudSyncRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(DeshiUiState())
    val uiState: StateFlow<DeshiUiState> = _uiState.asStateFlow()

    val cartItems: StateFlow<List<CartItemEntity>> = localRepo.cartFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val orders: StateFlow<List<CloudOrder>> = cloudRepo.observeOrders(userId)
        .catch { error ->
            handleStreamError(error, "অর্ডার লোড করা যায়নি")
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favorites: StateFlow<List<CloudFavorite>> = cloudRepo.observeFavorites(userId)
        .catch { error ->
            handleStreamError(error, "পছন্দ তালিকা লোড করা যায়নি")
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val addresses: StateFlow<List<CloudAddress>> = cloudRepo.observeAddresses(userId)
        .catch { error ->
            handleStreamError(error, "ঠিকানা লোড করা যায়নি")
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _messages = MutableSharedFlow<String>()
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    private val riderNames = listOf(
        "রাশেদুল ইসলাম" to "01711-884210",
        "তানভীর আহমেদ" to "01819-332904",
        "কামরুল হাসান" to "01912-556718",
        "সাকিবুল আলম" to "01674-901245",
    )

    init {
        viewModelScope.launch {
            cloudRepo.observePreferences(userId)
                .catch { error ->
                    handleStreamError(error, "প্রোফাইল সিঙ্ক করা যায়নি")
                }
                .collect { prefs ->
                    if (prefs != null) {
                        val dist = BangladeshDistricts.byId(prefs.selectedDistrictId)
                        _uiState.update {
                            it.copy(
                                selectedDistrict = dist,
                                areaDetailBn = prefs.areaDetailBn,
                                deshiPassActive = prefs.deshiPassActive,
                                loyaltyPoints = prefs.loyaltyPoints.toInt(),
                                isDarkTheme = prefs.darkTheme,
                                prefsExistInCloud = true,
                            )
                        }
                    }
                }
        }
    }

    private fun handleStreamError(error: Throwable, fallbackMsg: String) {
        val fsError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (fsError == null && error is CancellationException) throw error
        _uiState.update { it.copy(cloudErrorMessage = fsError?.message ?: fallbackMsg) }
    }

    private fun syncPreferencesToCloud() {
        val s = _uiState.value
        val prefs = UserPreferences(
            userId = userId,
            selectedDistrictId = s.selectedDistrict.id,
            areaDetailBn = s.areaDetailBn,
            deshiPassActive = s.deshiPassActive,
            loyaltyPoints = s.loyaltyPoints.toLong(),
            darkTheme = s.isDarkTheme,
        )
        viewModelScope.launch {
            val result = cloudRepo.savePreferences(prefs, exists = s.prefsExistInCloud)
            if (result.isSuccess) {
                _uiState.update { it.copy(prefsExistInCloud = true) }
            }
        }
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(currentTab = tab, selectedRestaurant = null, trackedOrderId = null) }
    }

    fun updateSearch(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun selectMood(mood: CravingMood) {
        _uiState.update { it.copy(selectedMood = mood) }
    }

    fun selectDivisionFilter(division: Division?) {
        _uiState.update { it.copy(selectedDivisionFilter = division) }
    }

    fun selectBazarCategory(categoryId: String) {
        _uiState.update { it.copy(selectedBazarCategory = categoryId) }
    }

    fun openDistrictPicker(open: Boolean) {
        _uiState.update { it.copy(showDistrictPicker = open) }
    }

    fun selectDistrict(district: DistrictInfo, customArea: String? = null) {
        val area = if (!customArea.isNullOrBlank()) {
            customArea.trim()
        } else {
            val firstUpazila = district.upazilaSampleBn.split(",").firstOrNull()?.trim() ?: "সদর"
            "$firstUpazila, ${district.nameBn}"
        }
        _uiState.update {
            it.copy(
                selectedDistrict = district,
                areaDetailBn = area,
                showDistrictPicker = false,
            )
        }
        syncPreferencesToCloud()
        emitMessage("${district.nameBn} জেলায় ডেলিভারি চালু হয়েছে (${district.tier.etaBn})")
    }

    fun openRestaurant(restaurant: Restaurant?) {
        _uiState.update { it.copy(selectedRestaurant = restaurant) }
    }

    fun openCartSheet(open: Boolean) {
        _uiState.update { it.copy(showCartSheet = open) }
    }

    fun openOrderTracker(orderId: String?) {
        _uiState.update { it.copy(trackedOrderId = orderId) }
    }

    fun setDeliveryMode(mode: DeliveryMode) {
        _uiState.update { it.copy(deliveryMode = mode) }
    }

    fun setPaymentMethod(method: PaymentMethod) {
        _uiState.update { it.copy(paymentMethod = method) }
    }

    fun setScheduleSlot(slotBn: String) {
        _uiState.update { it.copy(scheduleSlotBn = slotBn) }
    }

    fun addGroupMember(name: String) {
        val clean = name.trim()
        if (clean.isEmpty()) return
        _uiState.update {
            val updated = (it.groupMembers + clean).distinct()
            it.copy(groupMembers = updated, groupSplitCount = updated.size)
        }
    }

    fun setGroupSplitCount(count: Int) {
        val safe = count.coerceIn(1, 12)
        _uiState.update { state ->
            val members = if (safe < state.groupMembers.size) {
                state.groupMembers.take(safe)
            } else {
                state.groupMembers
            }
            state.copy(groupSplitCount = safe, groupMembers = members.ifEmpty { listOf("আপনি") })
        }
    }

    fun toggleDarkTheme() {
        _uiState.update { it.copy(isDarkTheme = !it.isDarkTheme) }
        syncPreferencesToCloud()
    }

    fun activateDeshiPass() {
        _uiState.update { it.copy(deshiPassActive = !it.deshiPassActive) }
        syncPreferencesToCloud()
        val active = _uiState.value.deshiPassActive
        emitMessage(
            if (active) "দেশীপাস চালু হয়েছে! ফ্রি ডেলিভারি ও অতিরিক্ত পয়েন্ট পাবেন।"
            else "দেশীপাস বন্ধ করা হয়েছে।"
        )
    }

    fun applyVoucher(code: String, subtotal: Int) {
        val trimmed = code.trim().uppercase()
        if (trimmed.isEmpty()) {
            _uiState.update { it.copy(appliedVoucher = null) }
            return
        }
        val voucher = DeshiCatalog.vouchers.find { it.code.equals(trimmed, ignoreCase = true) }
        if (voucher == null) {
            emitMessage("ভাউচার কোডটি সঠিক নয়। যেমন: DESHI64 বা FIRSTBD")
            return
        }
        if (subtotal < voucher.minOrderAmount) {
            emitMessage("এই ভাউচারের জন্য ন্যূনতম ${voucher.minOrderAmount.toBanglaTaka()} অর্ডার করুন")
            return
        }
        _uiState.update { it.copy(appliedVoucher = voucher) }
        emitMessage("${voucher.code} প্রোমো সফলভাবে প্রয়োগ হয়েছে!")
    }

    fun clearVoucher() {
        _uiState.update { it.copy(appliedVoucher = null) }
    }

    fun calculateDiscount(voucher: PromoVoucher?, subtotal: Int): Int {
        if (voucher == null || subtotal < voucher.minOrderAmount) return 0
        return if (voucher.percentOff != null) {
            ((subtotal * voucher.percentOff) / 100).coerceAtMost(voucher.maxDiscount)
        } else {
            voucher.discountAmount.coerceAtMost(subtotal)
        }
    }

    fun calculateDeliveryFee(items: List<CartItemEntity>, state: DeshiUiState): Int {
        if (items.isEmpty()) return 0
        if (state.deshiPassActive && !items.any { it.isInterDistrict }) return 0
        val hasInterDistrict = items.any { it.isInterDistrict }
        val base = if (hasInterDistrict) 90 else state.selectedDistrict.tier.baseFee
        return (base + state.deliveryMode.feeAdjustment).coerceAtLeast(0)
    }

    fun addMenuItemToCart(restaurant: Restaurant, item: MenuItem) {
        viewModelScope.launch {
            localRepo.addToCart(
                itemId = item.id,
                sourceNameBn = restaurant.nameBn,
                nameBn = item.nameBn,
                price = item.price,
                imageRes = item.imageRes,
                isInterDistrict = item.isInterDistrict,
                originDistrictBn = item.originDistrictBn,
            )
            emitMessage("${item.nameBn} কার্টে যোগ হয়েছে")
        }
    }

    fun addHeritageToCart(item: HeritageFood) {
        viewModelScope.launch {
            localRepo.addToCart(
                itemId = item.id,
                sourceNameBn = "${item.originDistrictBn} স্পেশাল হাব",
                nameBn = item.nameBn,
                price = item.price,
                imageRes = item.imageRes,
                isInterDistrict = true,
                originDistrictBn = item.originDistrictBn,
                unitBn = item.unitBn,
            )
            emitMessage("${item.originDistrictBn}-এর ${item.nameBn} কার্টে যোগ হয়েছে!")
        }
    }

    fun addBazarProductToCart(product: BazarProduct) {
        viewModelScope.launch {
            localRepo.addToCart(
                itemId = product.id,
                sourceNameBn = "দেশী বাজার • ${product.farmSourceBn}",
                nameBn = product.nameBn,
                price = product.price,
                imageRes = product.imageRes,
                unitBn = product.weightBn,
            )
            emitMessage("${product.nameBn} বাজারে যোগ হয়েছে")
        }
    }

    fun incrementCartItem(item: CartItemEntity) {
        viewModelScope.launch {
            localRepo.addToCart(
                itemId = item.itemId,
                sourceNameBn = item.sourceNameBn,
                nameBn = item.nameBn,
                price = item.price,
                imageRes = item.imageRes,
                isInterDistrict = item.isInterDistrict,
                originDistrictBn = item.originDistrictBn,
                unitBn = item.unitBn,
            )
        }
    }

    fun decrementCartItem(itemId: String) {
        viewModelScope.launch { localRepo.decrementOrRemove(itemId) }
    }

    fun removeCartItem(itemId: String) {
        viewModelScope.launch { localRepo.removeCartItem(itemId) }
    }

    fun toggleRestaurantFavorite(restaurant: Restaurant, currentFavorites: List<CloudFavorite>) {
        val isFav = currentFavorites.any { it.id == restaurant.id }
        viewModelScope.launch {
            val result = cloudRepo.toggleFavorite(
                CloudFavorite(
                    id = restaurant.id,
                    userId = userId,
                    titleBn = restaurant.nameBn,
                    subtitleBn = restaurant.cuisinesBn,
                    type = "restaurant",
                    rating = restaurant.rating,
                    imageKey = DrawableKeys.toKey(restaurant.imageRes),
                ),
                currentlyFav = isFav,
            )
            if (result.isSuccess) {
                emitMessage(if (isFav) "পছন্দ তালিকা থেকে সরানো হয়েছে" else "${restaurant.nameBn} ক্লাউডে সংরক্ষিত হয়েছে")
            } else {
                emitMessage("পছন্দ তালিকা আপডেট করা যায়নি")
            }
        }
    }

    fun toggleHeritageFavorite(item: HeritageFood, currentFavorites: List<CloudFavorite>) {
        val isFav = currentFavorites.any { it.id == item.id }
        viewModelScope.launch {
            val result = cloudRepo.toggleFavorite(
                CloudFavorite(
                    id = item.id,
                    userId = userId,
                    titleBn = item.nameBn,
                    subtitleBn = "${item.originDistrictBn} • ${item.giBadgeBn}",
                    type = "heritage",
                    rating = item.rating,
                    imageKey = DrawableKeys.toKey(item.imageRes),
                ),
                currentlyFav = isFav,
            )
            if (result.isSuccess) {
                emitMessage(if (isFav) "পছন্দ থেকে সরানো হয়েছে" else "${item.nameBn} ক্লাউডে সংরক্ষিত হয়েছে")
            } else {
                emitMessage("পছন্দ তালিকা আপডেট করা যায়নি")
            }
        }
    }

    fun saveCurrentAddress(label: String, landmark: String) {
        val s = _uiState.value
        if (label.isBlank()) return
        viewModelScope.launch {
            val result = cloudRepo.saveAddress(
                CloudAddress(
                    userId = userId,
                    labelBn = label.trim(),
                    districtId = s.selectedDistrict.id,
                    areaDetailBn = s.areaDetailBn,
                    landmarkBn = landmark.trim().ifEmpty { s.selectedDistrict.upazilaSampleBn.split(",").first() },
                    defaultAddress = false,
                ),
            )
            if (result.isSuccess) {
                emitMessage("ঠিকানা ক্লাউডে সংরক্ষিত হয়েছে (${s.selectedDistrict.nameBn})")
            } else {
                emitMessage("ঠিকানা সংরক্ষণ ব্যর্থ হয়েছে")
            }
        }
    }

    fun useSavedAddress(addr: CloudAddress) {
        val district = BangladeshDistricts.byId(addr.districtId)
        selectDistrict(district, addr.areaDetailBn)
    }

    fun deleteAddress(addressId: String) {
        viewModelScope.launch {
            val result = cloudRepo.deleteAddress(addressId)
            if (result.isFailure) {
                emitMessage("ঠিকানা মুছতে সমস্যা হয়েছে")
            }
        }
    }

    fun placeCurrentOrder() {
        val items = cartItems.value
        if (items.isEmpty()) return
        val state = _uiState.value
        val subtotal = items.sumOf { it.price * it.quantity }
        val fee = calculateDeliveryFee(items, state)
        val discount = calculateDiscount(state.appliedVoucher, subtotal)
        val total = (subtotal + fee - discount).coerceAtLeast(0)
        val summary = items.joinToString(", ") { "${it.nameBn} ×${it.quantity.toBanglaNumber()}" }
        val rider = riderNames.random()
        val codeNum = (1000..9999).random()
        val earnedPoints = (total / 25).coerceAtLeast(5)

        val order = CloudOrder(
            userId = userId,
            orderCode = "DF-$codeNum",
            summaryBn = summary,
            itemCount = items.sumOf { it.quantity }.toLong(),
            districtBn = state.selectedDistrict.nameBn,
            areaDetailBn = state.areaDetailBn,
            totalAmount = total.toLong(),
            discountAmount = discount.toLong(),
            deliveryModeBn = state.deliveryMode.labelBn,
            paymentMethodBn = state.paymentMethod.labelBn,
            scheduleSlotBn = state.scheduleSlotBn,
            groupSplitCount = state.groupSplitCount.toLong(),
            statusStep = 0L,
            riderNameBn = rider.first,
            riderPhone = rider.second,
            interDistrict = items.any { it.isInterDistrict },
        )

        viewModelScope.launch {
            val result = cloudRepo.createOrder(order)
            result.onSuccess { newOrderId ->
                localRepo.clearCart()
                _uiState.update {
                    it.copy(
                        showCartSheet = false,
                        appliedVoucher = null,
                        currentTab = AppTab.ORDERS,
                        trackedOrderId = newOrderId,
                        loyaltyPoints = it.loyaltyPoints + earnedPoints,
                    )
                }
                syncPreferencesToCloud()
                emitMessage("অর্ডার সফল ও ক্লাউডে সংরক্ষিত! +${earnedPoints.toBanglaNumber()} পয়েন্ট পেয়েছেন।")
            }.onFailure {
                emitMessage("অর্ডার সংরক্ষণ করতে সমস্যা হয়েছে। ইন্টারনেট সংযোগ দেখুন।")
            }
        }
    }

    fun advanceOrderStatus(order: CloudOrder) {
        if (order.statusStep >= 4L) return
        val next = (order.statusStep + 1L).coerceAtMost(4L)
        viewModelScope.launch {
            val result = cloudRepo.advanceOrderStep(order.id, next)
            if (result.isSuccess && next == 4L) {
                emitMessage("অর্ডার #${order.orderCode} সফলভাবে ডেলিভারি সম্পন্ন হয়েছে!")
            } else if (result.isFailure) {
                emitMessage("স্ট্যাটাস আপডেট করা যায়নি")
            }
        }
    }

    private fun emitMessage(text: String) {
        viewModelScope.launch { _messages.emit(text) }
    }

    class Factory(
        private val application: Application,
        private val userId: String,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            val localRepo = DeshiRepository(DeshiDatabase.getInstance(application).deshiDao())
            val cloudRepo = CloudSyncRepository(application)
            return DeshiViewModel(userId, localRepo, cloudRepo) as T
        }
    }
}
