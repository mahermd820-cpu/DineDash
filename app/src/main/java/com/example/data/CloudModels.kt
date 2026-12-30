package com.example.data

import androidx.annotation.Keep
import com.example.R
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class CloudOrder(
    @DocumentId val id: String = "",
    val userId: String = "",
    val orderCode: String = "",
    val summaryBn: String = "",
    val itemCount: Long = 1L,
    val districtBn: String = "",
    val areaDetailBn: String = "",
    val totalAmount: Long = 0L,
    val discountAmount: Long = 0L,
    val deliveryModeBn: String = "",
    val paymentMethodBn: String = "",
    val scheduleSlotBn: String = "",
    val groupSplitCount: Long = 1L,
    val statusStep: Long = 0L,
    val riderNameBn: String = "",
    val riderPhone: String = "",
    val interDistrict: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CloudFavorite(
    @DocumentId val id: String = "",
    val userId: String = "",
    val titleBn: String = "",
    val subtitleBn: String = "",
    val type: String = "restaurant",
    val rating: Double = 4.5,
    val imageKey: String = "hero_biryani",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CloudAddress(
    @DocumentId val id: String = "",
    val userId: String = "",
    val labelBn: String = "",
    val districtId: String = "dhaka",
    val areaDetailBn: String = "",
    val landmarkBn: String = "",
    val defaultAddress: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class UserPreferences(
    @DocumentId val id: String = "",
    val userId: String = "",
    val selectedDistrictId: String = "dhaka",
    val areaDetailBn: String = "ধানমন্ডি ২৭, ঢাকা",
    val deshiPassActive: Boolean = false,
    val loyaltyPoints: Long = 240L,
    val darkTheme: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

object DrawableKeys {
    fun toKey(resId: Int): String = when (resId) {
        R.drawable.img_heritage_foods -> "heritage_foods"
        R.drawable.img_fresh_bazar -> "fresh_bazar"
        R.drawable.img_bangladesh_delivery -> "bangladesh_delivery"
        else -> "hero_biryani"
    }

    fun toResId(key: String): Int = when (key) {
        "heritage_foods" -> R.drawable.img_heritage_foods
        "fresh_bazar" -> R.drawable.img_fresh_bazar
        "bangladesh_delivery" -> R.drawable.img_bangladesh_delivery
        else -> R.drawable.img_hero_biryani
    }
}
