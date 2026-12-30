package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingBasket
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BazarProduct
import com.example.data.CartItemEntity
import com.example.data.DeshiCatalog
import com.example.data.DistrictInfo
import com.example.ui.components.DeshiAsyncImage
import com.example.ui.components.DeshiPillBadge
import com.example.ui.toBanglaNumber
import com.example.ui.toBanglaTaka

@Composable
fun BazarScreen(
    selectedDistrict: DistrictInfo,
    selectedCategory: String,
    cartItems: List<CartItemEntity>,
    onSelectCategory: (String) -> Unit,
    onAddProduct: (BazarProduct) -> Unit,
    onDecrementProduct: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val products = remember(selectedCategory) {
        if (selectedCategory == "all") DeshiCatalog.bazarProducts
        else DeshiCatalog.bazarProducts.filter { it.categoryId == selectedCategory }
    }

    LazyColumn(
        contentPadding = PaddingValues(bottom = if (cartItems.isNotEmpty()) 110.dp else 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier.fillMaxSize(),
    ) {
        item {
            Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp)) {
                Text(
                    text = "দেশী বাজার • ফার্ম-টু-হোম",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "${selectedDistrict.nameBn}-এ তাজা সবজি, ফল, চাল ও ডিম সরাসরি কৃষকের হাব থেকে",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Fresh Bazar Banner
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
                        resId = R.drawable.img_fresh_bazar,
                        contentDescription = "তাজা গ্রোসারি ও ফার্ম-টু-হোম বাজার",
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xD9053E2A), Color(0x880E7A56), Color.Transparent),
                                ),
                            ),
                    )
                    Column(
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                    ) {
                        DeshiPillBadge(
                            text = "২০-৩০ মি. কুইক ডেলিভারি",
                            containerColor = Color(0xFFFFDE7A),
                            contentColor = Color(0xFF2D1A00),
                            icon = Icons.Filled.Eco,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "তাজা বাজার এখন\nএক ক্লিকেই ঘরে!",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                        )
                        Text(
                            text = "কোনো মধ্যস্বত্বভোগী নয় • ১০০% ফরমালিনমুক্ত",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.92f),
                        )
                    }
                }
            }
        }

        // Category Chips
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 16.dp),
            ) {
                item {
                    FilterChip(
                        selected = selectedCategory == "all",
                        onClick = { onSelectCategory("all") },
                        label = { Text("সব পণ্য") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.secondary,
                            selectedLabelColor = Color.White,
                        ),
                        modifier = Modifier.minimumInteractiveComponentSize(),
                    )
                }
                items(DeshiCatalog.bazarCategories) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat.id,
                        onClick = { onSelectCategory(cat.id) },
                        label = { Text(cat.titleBn) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.secondary,
                            selectedLabelColor = Color.White,
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("bazar_cat_${cat.id}"),
                    )
                }
            }
        }

        items(products, key = { it.id }) { product ->
            val qty = cartItems.find { it.itemId == product.id }?.quantity ?: 0
            BazarProductCard(
                product = product,
                quantity = qty,
                onAdd = { onAddProduct(product) },
                onDecrement = { onDecrementProduct(product.id) },
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }
    }
}

@Composable
private fun BazarProductCard(
    product: BazarProduct,
    quantity: Int,
    onAdd: () -> Unit,
    onDecrement: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(86.dp)
                    .clip(RoundedCornerShape(16.dp)),
            ) {
                DeshiAsyncImage(
                    resId = product.imageRes,
                    contentDescription = product.nameBn,
                    modifier = Modifier.fillMaxSize(),
                )
                DeshiPillBadge(
                    text = product.freshnessBadgeBn,
                    containerColor = Color(product.accentHex),
                    contentColor = Color.White,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(4.dp),
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = product.nameBn,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${product.weightBn} • ${product.farmSourceBn}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = product.price.toBanglaTaka(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                    if (product.originalPrice != null) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = product.originalPrice.toBanglaTaka(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textDecoration = TextDecoration.LineThrough,
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            if (quantity == 0) {
                Button(
                    onClick = onAdd,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary,
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("add_bazar_${product.id}"),
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "যোগ করুন", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(2.dp))
                    Text("যোগ", style = MaterialTheme.typography.labelMedium)
                }
            } else {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onDecrement) {
                            Icon(
                                imageVector = Icons.Filled.Remove,
                                contentDescription = "কমান",
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        Text(
                            text = quantity.toBanglaNumber(),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                        IconButton(onClick = onAdd) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = "বাড়ান",
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
