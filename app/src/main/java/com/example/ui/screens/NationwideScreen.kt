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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Public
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BangladeshDistricts
import com.example.data.CloudFavorite
import com.example.data.DeshiCatalog
import com.example.data.DistrictInfo
import com.example.data.Division
import com.example.data.HeritageFood
import com.example.ui.components.DeshiAsyncImage
import com.example.ui.components.DeshiPillBadge
import com.example.ui.theme.RatingStarGold
import com.example.ui.toBanglaNumber
import com.example.ui.toBanglaTaka
import com.example.ui.toRatingText

@Composable
fun NationwideScreen(
    selectedDistrict: DistrictInfo,
    selectedDivision: Division?,
    favorites: List<CloudFavorite>,
    hasCartItems: Boolean,
    onSelectDivision: (Division?) -> Unit,
    onAddHeritage: (HeritageFood) -> Unit,
    onToggleFavorite: (HeritageFood) -> Unit,
    onSwitchDistrict: (DistrictInfo) -> Unit,
    onOpenDistrictPicker: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val heritageList = remember(selectedDivision) {
        if (selectedDivision == null) DeshiCatalog.heritageFoods
        else DeshiCatalog.heritageFoods.filter { it.division == selectedDivision }
    }
    val districts = remember(selectedDivision) {
        BangladeshDistricts.search("", selectedDivision)
    }

    LazyColumn(
        contentPadding = PaddingValues(bottom = if (hasCartItems) 110.dp else 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier.fillMaxSize(),
    ) {
        item {
            Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp)) {
                Text(
                    text = "দেশজুড়ে স্বাদ ও ৬৪ জেলা নেটওয়ার্ক",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "এক জেলার বিখ্যাত GI খাবার অন্য জেলায় পৌঁছায় কোল্ড-বক্স এক্সপ্রেসে!",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Heritage Hero Banner
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 8.5f),
                ) {
                    DeshiAsyncImage(
                        resId = R.drawable.img_heritage_foods,
                        contentDescription = "সারা বাংলাদেশের ঐতিহ্যবাহী খাবার",
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0x44000000), Color(0xCC1A0E09)),
                                ),
                            ),
                    )
                    Column(
                        verticalArrangement = Arrangement.Bottom,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            DeshiPillBadge(
                                text = "৮ বিভাগ • ৬৪ জেলা",
                                containerColor = MaterialTheme.colorScheme.secondary,
                                contentColor = Color.White,
                                icon = Icons.Filled.Public,
                            )
                            DeshiPillBadge(
                                text = "${BangladeshDistricts.totalHubs.toBanglaNumber()}+ ডেলিভারি হাব",
                                containerColor = Color(0xFFFFC857),
                                contentColor = Color(0xFF3E1F00),
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "বগুড়ার দই থেকে বরিশালের ইলিশ — আপনার ঠিকানা ${selectedDistrict.nameBn}-এ!",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                        )
                    }
                }
            }
        }

        // Division Filters
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 16.dp),
            ) {
                item {
                    FilterChip(
                        selected = selectedDivision == null,
                        onClick = { onSelectDivision(null) },
                        label = { Text("সকল বিভাগ (৮)") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                        modifier = Modifier.minimumInteractiveComponentSize(),
                    )
                }
                items(Division.entries) { div ->
                    FilterChip(
                        selected = selectedDivision == div,
                        onClick = { onSelectDivision(if (selectedDivision == div) null else div) },
                        label = { Text(div.nameBn) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("division_chip_${div.name.lowercase()}"),
                    )
                }
            }
        }

        // Inter-district GI Foods
        item {
            Text(
                text = "আন্তঃজেলা বিখ্যাত GI ও ঐতিহ্যবাহী খাবার",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }

        items(heritageList, key = { it.id }) { food ->
            val isFav = favorites.any { it.id == food.id }
            HeritageFoodCard(
                food = food,
                isFavorite = isFav,
                onAddToCart = { onAddHeritage(food) },
                onToggleFavorite = { onToggleFavorite(food) },
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }

        // Full 64-District Interactive Hub Explorer
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "সক্রিয় জেলা ও হাব তালিকা (${districts.size.toBanglaNumber()})",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "ট্যাপ করেই আপনার ডেলিভারি জেলা পরিবর্তন করুন",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Button(
                    onClick = onOpenDistrictPicker,
                    shape = RoundedCornerShape(50),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                ) {
                    Text("সার্চ করুন", style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        items(districts, key = { "hub_${it.id}" }) { dist ->
            val isCurrent = dist.id == selectedDistrict.id
            Surface(
                color = if (isCurrent) {
                    MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                } else {
                    MaterialTheme.colorScheme.surface
                },
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(
                    1.dp,
                    if (isCurrent) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clickable { onSwitchDistrict(dist) },
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(12.dp),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${dist.nameBn} • ${dist.division.nameBn}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "${dist.hubsCount.toBanglaNumber()}টি হাব • ${dist.upazilaSampleBn}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "বিখ্যাত: ${dist.famousFoodBn}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                    }
                    DeshiPillBadge(
                        text = if (isCurrent) "সক্রিয়" else dist.tier.etaBn,
                        containerColor = if (isCurrent) {
                            MaterialTheme.colorScheme.secondary
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        },
                        contentColor = if (isCurrent) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun HeritageFoodCard(
    food: HeritageFood,
    isFavorite: Boolean,
    onAddToCart: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(145.dp),
            ) {
                DeshiAsyncImage(
                    resId = food.imageRes,
                    contentDescription = food.nameBn,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0x44000000), Color.Transparent, Color(0x99000000)),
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
                    DeshiPillBadge(
                        text = "${food.originDistrictBn} • ${food.giBadgeBn}",
                        containerColor = Color(food.accentHex),
                        contentColor = Color.White,
                        icon = Icons.Filled.Verified,
                    )
                    Surface(
                        color = Color.White.copy(alpha = 0.9f),
                        shape = CircleShape,
                    ) {
                        IconButton(onClick = onToggleFavorite) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = "পছন্দে যোগ করুন",
                                tint = if (isFavorite) MaterialTheme.colorScheme.primary else Color(0xFF443733),
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(10.dp),
                ) {
                    DeshiPillBadge(
                        text = food.packagingNoteBn,
                        containerColor = Color(0xE60E7A56),
                        contentColor = Color.White,
                        icon = Icons.Filled.LocalShipping,
                    )
                }
            }
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = food.nameBn,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                    )
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        tint = RatingStarGold,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = food.rating.toRatingText(),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = food.descriptionBn,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "🚚 ${food.shippingEtaBn} • ${food.unitBn}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = food.price.toBanglaTaka(),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Button(
                        onClick = onAddToCart,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("add_heritage_${food.id}"),
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("কার্টে নিন", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}
