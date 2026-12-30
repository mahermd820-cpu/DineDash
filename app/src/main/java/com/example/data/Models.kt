package com.example.data

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable

enum class Division(val nameBn: String, val nameEn: String) {
    DHAKA("ঢাকা", "Dhaka"),
    CHATTOGRAM("চট্টগ্রাম", "Chattogram"),
    RAJSHAHI("রাজশাহী", "Rajshahi"),
    KHULNA("খুলনা", "Khulna"),
    SYLHET("সিলেট", "Sylhet"),
    BARISHAL("বরিশাল", "Barishal"),
    RANGPUR("রংপুর", "Rangpur"),
    MYMENSINGH("ময়মনসিংহ", "Mymensingh"),
}

enum class DeliveryTier(
    val labelBn: String,
    val etaBn: String,
    val baseFee: Int,
) {
    EXPRESS_CITY("এক্সপ্রেস সিটি", "২৫-৩৫ মি.", 35),
    DISTRICT_HUB("জেলা হাব এক্সপ্রেস", "৩৫-৫০ মি.", 45),
    UNION_RELAY("উপজেলা ও ইউনিয়ন রিলে", "৫০-৭৫ মি.", 55),
}

@Immutable
data class DistrictInfo(
    val id: String,
    val nameBn: String,
    val nameEn: String,
    val division: Division,
    val tier: DeliveryTier,
    val hubsCount: Int,
    val famousFoodBn: String,
    val upazilaSampleBn: String,
)

enum class CravingMood(val id: String, val labelBn: String, val emoji: String) {
    ALL("all", "সব", "🍽️"),
    RAINY("rainy", "বৃষ্টি দিনের খিচুড়ি", "🌧️"),
    BUDGET("budget", "৳১৫০ বাজেট", "💰"),
    FAMILY("family", "ফ্যামিলি প্যাক", "👨‍👩‍👧‍👦"),
    HEALTHY("healthy", "হেলদি ফুড", "🥗"),
    SWEET("sweet", "মিষ্টি মুখ", "🍮"),
    LATE_NIGHT("night", "রাতের ক্ষুধা", "🌙"),
}

@Immutable
data class MenuItem(
    val id: String,
    val restaurantId: String,
    val nameBn: String,
    val descriptionBn: String,
    val price: Int,
    val originalPrice: Int? = null,
    val categoryBn: String,
    val rating: Double = 4.7,
    val isBestseller: Boolean = false,
    val isSpicy: Boolean = false,
    val isVeg: Boolean = false,
    val caloriesKcal: Int = 420,
    val moodTags: Set<String> = emptySet(),
    val isInterDistrict: Boolean = false,
    val originDistrictBn: String = "",
    @DrawableRes val imageRes: Int,
    val accentHex: Long = 0xFFCB253B,
)

@Immutable
data class Restaurant(
    val id: String,
    val nameBn: String,
    val taglineBn: String,
    val cuisinesBn: String,
    val rating: Double,
    val reviewCount: Int,
    val etaMin: Int,
    val deliveryFee: Int,
    val discountBadgeBn: String? = null,
    val isVerifiedHalal: Boolean = true,
    val isFeatured: Boolean = false,
    val isOpenNow: Boolean = true,
    val supportsGroupOrder: Boolean = true,
    val isNationwideHub: Boolean = false,
    val originDistrictBn: String = "সকল জেলা",
    val moodTags: Set<String> = emptySet(),
    @DrawableRes val imageRes: Int,
    val menu: List<MenuItem>,
)

@Immutable
data class HeritageFood(
    val id: String,
    val nameBn: String,
    val originDistrictBn: String,
    val division: Division,
    val descriptionBn: String,
    val price: Int,
    val unitBn: String,
    val shippingEtaBn: String,
    val packagingNoteBn: String,
    val giBadgeBn: String,
    val rating: Double,
    @DrawableRes val imageRes: Int,
    val accentHex: Long,
)

@Immutable
data class BazarCategory(
    val id: String,
    val titleBn: String,
    val subtitleBn: String,
    val accentHex: Long,
)

@Immutable
data class BazarProduct(
    val id: String,
    val categoryId: String,
    val nameBn: String,
    val weightBn: String,
    val price: Int,
    val originalPrice: Int? = null,
    val farmSourceBn: String,
    val freshnessBadgeBn: String,
    @DrawableRes val imageRes: Int,
    val accentHex: Long,
)

@Immutable
data class PromoVoucher(
    val code: String,
    val titleBn: String,
    val subtitleBn: String,
    val discountAmount: Int,
    val minOrderAmount: Int,
    val percentOff: Int? = null,
    val maxDiscount: Int = 200,
)

enum class DeliveryMode(val labelBn: String, val subtitleBn: String, val feeAdjustment: Int) {
    EXPRESS("দ্রুত রাইডার", "সরাসরি আপনার ঠিকানায়", 0),
    ECO_SAVER("ইকো সেভার", "রুট শেয়ারে ছাড় (১৫ মি. বেশি)", -20),
    BAZAR_HUB("বাজার হাব পিকআপ", "নিকটস্থ ইউনিয়ন/বাজার পয়েন্টে", -35),
}

enum class PaymentMethod(val labelBn: String, val subtitleBn: String) {
    BKASH("বিকাশ (bKash)", "ইনস্ট্যান্ট পেমেন্ট"),
    NAGAD("নগদ (Nagad)", "০% ক্যাশব্যাক অফার"),
    ROCKET("রকেট (Rocket)", "সহজ মোবাইল পে"),
    CARD("ভিসা / মাস্টারকার্ড", "নিরাপদ কার্ড পে"),
    COD("ক্যাশ অন ডেলিভারি", "খাবার হাতে পেয়ে পেমেন্ট"),
}

enum class AppTab(val labelBn: String) {
    HOME("হোম"),
    NATIONWIDE("দেশজুড়ে"),
    BAZAR("বাজার"),
    ORDERS("অর্ডার"),
    PROFILE("প্রোফাইল"),
}

object OrderStatusSteps {
    val LABELS = listOf(
        "অর্ডার নিশ্চিত হয়েছে",
        "রান্নাঘরে প্রস্তুত হচ্ছে",
        "হাব / রাইডার পিকআপ করেছে",
        "রাইডার আপনার পথে আছে",
        "সফলভাবে ডেলিভারি সম্পন্ন",
    )

    val SUBTITLES = listOf(
        "রেস্টুরেন্ট ও নিকটস্থ জেলা হাব আপনার অর্ডার গ্রহণ করেছে",
        "তাজা উপকরণে গরম খাবার ও সিলড প্যাকেজিং তৈরি হচ্ছে",
        "থার্মাল ইনসুলেটেড বক্সে খাবারটি রাইডারের কাছে হস্তান্তর হয়েছে",
        "রাইডার আপনার ঠিকানা থেকে প্রায় ১.২ কিমি দূরে রয়েছেন",
        "ধন্যবাদ! খাবার উপভোগ করুন এবং রিভিউ দিন",
    )
}
