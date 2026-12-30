package com.example.data

import kotlinx.coroutines.flow.Flow

class DeshiRepository(private val dao: DeshiDao) {
    val cartFlow: Flow<List<CartItemEntity>> = dao.observeCart()
    val ordersFlow: Flow<List<OrderEntity>> = dao.observeOrders()
    val favoritesFlow: Flow<List<FavoriteEntity>> = dao.observeFavorites()
    val addressesFlow: Flow<List<SavedAddressEntity>> = dao.observeAddresses()

    suspend fun addToCart(
        itemId: String,
        sourceNameBn: String,
        nameBn: String,
        price: Int,
        imageRes: Int,
        isInterDistrict: Boolean = false,
        originDistrictBn: String = "",
        unitBn: String = "",
    ) {
        val existing = dao.getCartItem(itemId)
        val newQty = (existing?.quantity ?: 0) + 1
        dao.upsertCartItem(
            CartItemEntity(
                itemId = itemId,
                sourceNameBn = sourceNameBn,
                nameBn = nameBn,
                price = price,
                quantity = newQty,
                isInterDistrict = isInterDistrict,
                originDistrictBn = originDistrictBn,
                imageRes = imageRes,
                unitBn = unitBn,
            ),
        )
    }

    suspend fun decrementOrRemove(itemId: String) {
        val existing = dao.getCartItem(itemId) ?: return
        if (existing.quantity <= 1) {
            dao.deleteCartItem(itemId)
        } else {
            dao.upsertCartItem(existing.copy(quantity = existing.quantity - 1))
        }
    }

    suspend fun removeCartItem(itemId: String) = dao.deleteCartItem(itemId)

    suspend fun clearCart() = dao.clearCart()

    suspend fun placeOrder(order: OrderEntity): Long {
        val id = dao.insertOrder(order)
        dao.clearCart()
        return id
    }

    suspend fun advanceOrderStatus(orderId: Long, nextStep: Int) {
        dao.updateOrderStep(orderId, nextStep.coerceIn(0, OrderStatusSteps.LABELS.lastIndex))
    }

    suspend fun toggleFavorite(fav: FavoriteEntity, currentlyFav: Boolean) {
        if (currentlyFav) {
            dao.deleteFavorite(fav.id)
        } else {
            dao.insertFavorite(fav)
        }
    }

    suspend fun saveAddress(address: SavedAddressEntity) = dao.insertAddress(address)

    suspend fun deleteAddress(id: Long) = dao.deleteAddress(id)

    suspend fun setDefaultAddress(id: Long) = dao.setDefaultAddress(id)
}
