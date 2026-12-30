package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeliveryDining
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBasket
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppTab
import com.example.data.CloudFavorite
import com.example.data.CravingMood
import com.example.data.DeshiCatalog
import com.example.data.DistrictInfo
import com.example.data.Restaurant
import com.example.ui.components.CoverageHighlightBanner
import com.example.ui.components.DeshiAsyncImage
import com.example.ui.components.DeshiPillBadge
import com.example.ui.theme.RatingStarGold
import com.example.ui.toBanglaNumber
import com.example.ui.toBanglaTaka
import com.example.ui.toRatingText

@Composable
fun HomeScreen(
    selectedDistrict: DistrictInfo,
    areaDetailBn: String,
    searchQuery: String,
    selectedMood: CravingMood,
    favorites: List<CloudFavorite>,
    deshiPassActive: Boolean,
    hasCartItems: Boolean,
    onSearchChange: (String) -> Unit,
    onMoodSelect: (CravingMood) -> Unit,
    onOpenDistrictPicker: () -> Unit,
    onNavigateTab: (AppTab) -> Unit,
    onOpenRestaurant: (Restaurant) -> Unit,
    onToggleFavorite: (Restaurant) -> Unit,
    onApplyQuickPromo: () -> Unit,
    onOpenCartForGroup: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val filteredRestaurants = remember(searchQuery, selectedMood) {
        DeshiCatalog.restaurants.filter { r ->
            val matchesMood = selectedMood == CravingMood.ALL || r.moodTags.contains(selectedMood.id)
            val q = searchQuery.trim()
            val matchesQuery = q.isEmpty() ||
                r.nameBn.contains(q, ignoreCase = true) ||
                r.cuisinesBn.contains(q, ignoreCase = true) ||
                r.menu.any { it.nameBn.contains(q, ignoreCase = true) }
            matchesMood && matchesQuery
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(bottom = if (hasCartItems) 110.dp else 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier.fillMaxSize(),
    ) {
        // Location Header Bar
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                                MaterialTheme.colorScheme.background,
                            ),
                        ),
                    )
                    .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 6.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .testTag("location_picker_button")
                            .clickable(onClick = onOpenDistrictPicker)
                            .padding(vertical = 4.dp, horizontal = 2.dp),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LocationOn,
                                contentDescription = "জেলা নির্বাচন করুন",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "${selectedDistrict.nameBn} জেলা",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Icon(
                                    imageVector = Icons.Filled.KeyboardArrowDown,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            Text(
                                text = "$areaDetailBn • ${selectedDistrict.tier.etaBn}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))
                    DeshiPillBadge(
                        text = "৬৪ জেলা লাইভ",
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.onSecondary,
                        icon = Icons.Filled.Public,
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Search bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text("কাচ্চি, খিচুড়ি, মিষ্টি বা রেস্টুরেন্ট খুঁজুন...") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = "খুঁজুন",
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(Icons.Filled.Close, contentDescription = "মুছুন")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_search_input"),
                )
            }
        }

        // Hero Banner
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clickable(onClick = onApplyQuickPromo),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f),
                ) {
                    DeshiAsyncImage(
                        resId = R.drawable.img_hero_biryani,
                        contentDescription = "ঢাকার ঐতিহ্যবাহী কাচ্চি বিরিয়ানি",
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        Color(0xE61F090D),
                                        Color(0x993D0B14),
                                        Color.Transparent,
                                    ),
                                ),
                            ),
                    )
                    Column(
                        verticalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                    ) {
                        DeshiPillBadge(
                            text = "কোড: DESHI64 • ৳৬৪ ছাড়",
                            containerColor = Color(0xFFFFC857),
                            contentColor = Color(0xFF3B1E00),
                            icon = Icons.Filled.Bolt,
                        )
                        Column {
                            Text(
                                text = "ফুডপান্ডা ও ফুড়ির চেয়ে\nআরও এগিয়ে — পুরো দেশে!",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "শহর, উপজেলা ও ইউনিয়ন হাবে গরম খাবার ডেলিভারি",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.92f),
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(
                                onClick = {
                                    onApplyQuickPromo()
                                    onOpenRestaurant(DeshiCatalog.restaurants.first())
                                },
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = Color.White,
                                ),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                                modifier = Modifier.testTag("hero_order_now_btn"),
                            ) {
                                Text(
                                    text = "এখনই অর্ডার করুন",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4 Quick Service Tiles
        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            ) {
                QuickServiceTile(
                    title = "ফুড এক্সপ্রেস",
                    subtitle = "২৫-৩৫ মি.",
                    icon = Icons.Filled.DeliveryDining,
                    tint = MaterialTheme.colorScheme.primary,
                    bg = MaterialTheme.colorScheme.primaryContainer,
                    onClick = { onMoodSelect(CravingMood.ALL) },
                    modifier = Modifier.weight(1f),
                )
                QuickServiceTile(
                    title = "৬৪ জেলা স্বাদ",
                    subtitle = "GI স্পেশাল",
                    icon = Icons.Filled.LocalShipping,
                    tint = MaterialTheme.colorScheme.tertiary,
                    bg = MaterialTheme.colorScheme.tertiaryContainer,
                    onClick = { onNavigateTab(AppTab.NATIONWIDE) },
                    modifier = Modifier.weight(1f),
                )
                QuickServiceTile(
                    title = "দেশী বাজার",
                    subtitle = "তাজা গ্রোসারি",
                    icon = Icons.Filled.ShoppingBasket,
                    tint = MaterialTheme.colorScheme.secondary,
                    bg = MaterialTheme.colorScheme.secondaryContainer,
                    onClick = { onNavigateTab(AppTab.BAZAR) },
                    modifier = Modifier.weight(1f),
                )
                QuickServiceTile(
                    title = "গ্রুপ অর্ডার",
                    subtitle = "বিল স্প্লিট",
                    icon = Icons.Filled.Groups,
                    tint = Color(0xFF0284C7),
                    bg = Color(0xFFDDF2FF),
                    onClick = onOpenCartForGroup,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // Active District Hub Banner
        item {
            CoverageHighlightBanner(
                district = selectedDistrict,
                onChangeDistrict = onOpenDistrictPicker,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }

        // Mood & Budget Smart Match Chips
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "আজকে কী খেতে ইচ্ছা করছে? (স্মার্ট মুড)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                ) {
                    items(CravingMood.entries) { mood ->
                        FilterChip(
                            selected = selectedMood == mood,
                            onClick = { onMoodSelect(mood) },
                            label = {
                                Text(
                                    text = "${mood.emoji} ${mood.labelBn}",
                                    fontWeight = if (selectedMood == mood) FontWeight.Bold else FontWeight.Medium,
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                containerColor = MaterialTheme.colorScheme.surface,
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selectedMood == mood,
                                borderColor = MaterialTheme.colorScheme.outlineVariant,
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("mood_chip_${mood.id}"),
                        )
                    }
                }
            }
        }

        // DeshiPass / Free Delivery Teaser
        item {
            Surface(
                color = if (deshiPassActive) {
                    MaterialTheme.colorScheme.secondaryContainer
                } else {
                    MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.85f)
                },
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clickable { onNavigateTab(AppTab.PROFILE) },
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocalOffer,
                        contentDescription = null,
                        tint = if (deshiPassActive) {
                            MaterialTheme.colorScheme.secondary
                        } else {
                            MaterialTheme.colorScheme.tertiary
                        },
                        modifier = Modifier.size(26.dp),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (deshiPassActive) {
                                "দেশীপাস চালু আছে! ফ্রি ডেলিভারি উপভোগ করুন"
                            } else {
                                "দেশীপাস • ৬৪ জেলায় ফ্রি ডেলিভারি ও ২× পয়েন্ট"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "ইকো সেভার ও বাজার হাব পিকআপে আরও ৳৩৫ পর্যন্ত ছাড়",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Icon(
                        imageVector = Icons.Filled.Schedule,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }

        // Section Header
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            ) {
                Text(
                    text = "${selectedDistrict.nameBn}-এ জনপ্রিয় রেস্টুরেন্ট",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "${filteredRestaurants.size.toBanglaNumber()}টি খোলা",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.Bold,
                )
            }
        }

        if (filteredRestaurants.isEmpty()) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(28.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(44.dp),
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "কোনো রেস্টুরেন্ট পাওয়া যায়নি",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "অন্য একটি মুড বা খাবারের নাম দিয়ে চেষ্টা করুন",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        } else {
            items(filteredRestaurants, key = { it.id }) { restaurant ->
                val isFav = favorites.any { it.id == restaurant.id }
                RestaurantCard(
                    restaurant = restaurant,
                    district = selectedDistrict,
                    isFavorite = isFav,
                    deshiPassActive = deshiPassActive,
                    onClick = { onOpenRestaurant(restaurant) },
                    onToggleFavorite = { onToggleFavorite(restaurant) },
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
        }
    }
}

@Composable
private fun QuickServiceTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    tint: Color,
    bg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(bg),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = tint,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun RestaurantCard(
    restaurant: Restaurant,
    district: DistrictInfo,
    isFavorite: Boolean,
    deshiPassActive: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val computedFee = if (deshiPassActive) 0 else district.tier.baseFee
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .testTag("restaurant_card_${restaurant.id}")
            .clickable(onClick = onClick),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(162.dp),
            ) {
                DeshiAsyncImage(
                    resId = restaurant.imageRes,
                    contentDescription = restaurant.nameBn,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0x33000000), Color.Transparent, Color(0x88000000)),
                            ),
                        ),
                )
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                ) {
                    if (restaurant.discountBadgeBn != null) {
                        DeshiPillBadge(
                            text = restaurant.discountBadgeBn,
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = Color.White,
                        )
                    } else {
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                    Surface(
                        color = Color.White.copy(alpha = 0.92f),
                        shape = CircleShape,
                    ) {
                        IconButton(
                            onClick = onToggleFavorite,
                            modifier = Modifier.testTag("fav_btn_${restaurant.id}"),
                        ) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = "পছন্দে যোগ করুন",
                                tint = if (isFavorite) MaterialTheme.colorScheme.primary else Color(0xFF443733),
                                modifier = Modifier.size(21.dp),
                            )
                        }
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(10.dp),
                ) {
                    if (restaurant.isVerifiedHalal) {
                        DeshiPillBadge(
                            text = "১০০% হালাল",
                            containerColor = Color(0xE60E7A56),
                            contentColor = Color.White,
                            icon = Icons.Filled.Verified,
                        )
                    }
                    if (restaurant.supportsGroupOrder) {
                        DeshiPillBadge(
                            text = "গ্রুপ অর্ডার",
                            containerColor = Color(0xE61F1614),
                            contentColor = Color.White,
                            icon = Icons.Filled.Groups,
                        )
                    }
                }
            }

            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = restaurant.nameBn,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        shape = RoundedCornerShape(50),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = null,
                                tint = RatingStarGold,
                                modifier = Modifier.size(14.dp),
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = restaurant.rating.toRatingText(),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = restaurant.cuisinesBn,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = "⏱ ${district.tier.etaBn}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = if (computedFee == 0) "ডেলিভারি ফ্রি" else "ডেলিভারি ${computedFee.toBanglaTaka()}",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (computedFee == 0) {
                            MaterialTheme.colorScheme.secondary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "• ${restaurant.reviewCount.toBanglaNumber()}+ রিভিউ",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
