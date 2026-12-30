package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey val itemId: String,
    val sourceNameBn: String,
    val nameBn: String,
    val price: Int,
    val quantity: Int,
    val isInterDistrict: Boolean = false,
    val originDistrictBn: String = "",
    val imageRes: Int,
    val unitBn: String = "",
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val orderCode: String,
    val summaryBn: String,
    val itemCount: Int,
    val districtBn: String,
    val areaDetailBn: String,
    val totalAmount: Int,
    val discountAmount: Int,
    val deliveryModeBn: String,
    val paymentMethodBn: String,
    val scheduleSlotBn: String,
    val groupSplitCount: Int,
    val statusStep: Int, // 0..4
    val riderNameBn: String,
    val riderPhone: String,
    val isInterDistrict: Boolean,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val id: String,
    val titleBn: String,
    val subtitleBn: String,
    val type: String, // "restaurant" | "heritage"
    val rating: Double,
    val imageRes: Int,
)

@Entity(tableName = "saved_addresses")
data class SavedAddressEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val labelBn: String,
    val districtId: String,
    val areaDetailBn: String,
    val landmarkBn: String,
    val isDefault: Boolean = false,
)

@Dao
interface DeshiDao {
    // Cart
    @Query("SELECT * FROM cart_items ORDER BY rowid ASC")
    fun observeCart(): Flow<List<CartItemEntity>>

    @Query("SELECT * FROM cart_items WHERE itemId = :itemId LIMIT 1")
    suspend fun getCartItem(itemId: String): CartItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCartItem(item: CartItemEntity)

    @Query("DELETE FROM cart_items WHERE itemId = :itemId")
    suspend fun deleteCartItem(itemId: String)

    @Query("DELETE FROM cart_items")
    suspend fun clearCart()

    // Orders
    @Query("SELECT * FROM orders ORDER BY createdAt DESC")
    fun observeOrders(): Flow<List<OrderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: OrderEntity): Long

    @Query("UPDATE orders SET statusStep = :step WHERE id = :orderId")
    suspend fun updateOrderStep(orderId: Long, step: Int)

    // Favorites
    @Query("SELECT * FROM favorites ORDER BY rowid DESC")
    fun observeFavorites(): Flow<List<FavoriteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(fav: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE id = :id")
    suspend fun deleteFavorite(id: String)

    // Saved Addresses
    @Query("SELECT * FROM saved_addresses ORDER BY isDefault DESC, id DESC")
    fun observeAddresses(): Flow<List<SavedAddressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAddress(addr: SavedAddressEntity)

    @Query("DELETE FROM saved_addresses WHERE id = :id")
    suspend fun deleteAddress(id: Long)

    @Query("UPDATE saved_addresses SET isDefault = CASE WHEN id = :id THEN 1 ELSE 0 END")
    suspend fun setDefaultAddress(id: Long)
}

@Database(
    entities = [
        CartItemEntity::class,
        OrderEntity::class,
        FavoriteEntity::class,
        SavedAddressEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class DeshiDatabase : RoomDatabase() {
    abstract fun deshiDao(): DeshiDao

    companion object {
        @Volatile
        private var INSTANCE: DeshiDatabase? = null

        fun getInstance(context: Context): DeshiDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    DeshiDatabase::class.java,
                    "deshifood_db",
                ).build().also { INSTANCE = it }
            }
        }
    }
}
