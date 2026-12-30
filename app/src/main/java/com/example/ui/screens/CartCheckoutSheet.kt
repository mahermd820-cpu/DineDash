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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CartItemEntity
import com.example.data.DeliveryMode
import com.example.data.DeshiCatalog
import com.example.data.PaymentMethod
import com.example.ui.DeshiUiState
import com.example.ui.components.DeshiAsyncImage
import com.example.ui.toBanglaNumber
import com.example.ui.toBanglaTaka
import kotlin.math.ceil

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartCheckoutSheet(
    uiState: DeshiUiState,
    cartItems: List<CartItemEntity>,
    deliveryFee: Int,
    discountAmount: Int,
    onDismiss: () -> Unit,
    onIncrement: (CartItemEntity) -> Unit,
    onDecrement: (String) -> Unit,
    onRemove: (String) -> Unit,
    onOpenDistrictPicker: () -> Unit,
    onSetDeliveryMode: (DeliveryMode) -> Unit,
    onSetScheduleSlot: (String) -> Unit,
    onSetPaymentMethod: (PaymentMethod) -> Unit,
    onSetGroupCount: (Int) -> Unit,
    onAddGroupMember: (String) -> Unit,
    onApplyVoucher: (String, Int) -> Unit,
    onClearVoucher: () -> Unit,
    onPlaceOrder: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val subtotal = cartItems.sumOf { it.price * it.quantity }
    val grandTotal = (subtotal + deliveryFee - discountAmount).coerceAtLeast(0)
    val perPerson = if (uiState.groupSplitCount > 0) {
        ceil(grandTotal.toDouble() / uiState.groupSplitCount).toInt()
    } else grandTotal

    var voucherInput by remember { mutableStateOf(uiState.appliedVoucher?.code ?: "") }
    var memberName by remember { mutableStateOf("") }

    val scheduleSlots = listOf(
        "এখনই ডেলিভারি (Instant)",
        "দুপুর ১:৩০",
        "বিকাল ৫:০০",
        "রাত ৮:৩০",
        "আগামীকাল সকাল",
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 680.dp)
                .padding(horizontal = 16.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(
                    imageVector = Icons.Filled.ShoppingBag,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "কার্ট ও চেকআউট",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "বন্ধ করুন")
                }
            }

            if (cartItems.isEmpty()) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.ShoppingBag,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(56.dp),
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "আপনার কার্টটি এখন খালি",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "যেকোনো রেস্টুরেন্ট, ৬৪ জেলা স্পেশাল বা বাজার থেকে খাবার যোগ করুন।",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = PaddingValues(vertical = 10.dp),
                    modifier = Modifier.weight(1f, fill = false),
                ) {
                    // Delivery Destination
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onOpenDistrictPicker),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(12.dp),
                            ) {
                                Icon(
                                    Icons.Filled.LocationOn,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "ডেলিভারি: ${uiState.selectedDistrict.nameBn} জেলা",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        text = uiState.areaDetailBn,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Text(
                                    text = "পরিবর্তন",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.secondary,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }

                    // Cart Items
                    items(cartItems, key = { it.itemId }) { item ->
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(10.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(RoundedCornerShape(12.dp)),
                                ) {
                                    DeshiAsyncImage(
                                        resId = item.imageRes,
                                        contentDescription = item.nameBn,
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.nameBn,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = if (item.isInterDistrict) {
                                            "🚚 ${item.originDistrictBn} থেকে এক্সপ্রেস"
                                        } else item.sourceNameBn,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = (item.price * item.quantity).toBanglaTaka(),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = { onDecrement(item.itemId) }) {
                                        Icon(Icons.Filled.Remove, contentDescription = "কমান", modifier = Modifier.size(18.dp))
                                    }
                                    Text(
                                        text = item.quantity.toBanglaNumber(),
                                        fontWeight = FontWeight.Bold,
                                    )
                                    IconButton(onClick = { onIncrement(item) }) {
                                        Icon(Icons.Filled.Add, contentDescription = "বাড়ান", modifier = Modifier.size(18.dp))
                                    }
                                    IconButton(onClick = { onRemove(item.itemId) }) {
                                        Icon(
                                            Icons.Filled.Delete,
                                            contentDescription = "সরান",
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Delivery Mode (Express / Eco-Saver / Bazar Hub Pickup)
                    item {
                        Text(
                            text = "ডেলিভারি মোড বেছে নিন",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            DeliveryMode.entries.forEach { mode ->
                                val selected = uiState.deliveryMode == mode
                                Surface(
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                                    } else MaterialTheme.colorScheme.surface,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(
                                        if (selected) 1.5.dp else 1.dp,
                                        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onSetDeliveryMode(mode) },
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(mode.labelBn, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                            Text(mode.subtitleBn, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        Text(
                                            text = when {
                                                mode.feeAdjustment < 0 -> "${mode.feeAdjustment.toBanglaNumber()}৳ ছাড়"
                                                else -> "স্ট্যান্ডার্ড"
                                            },
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (mode.feeAdjustment < 0) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Scheduled Time Slot
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Schedule, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "ডেলিভারির সময় (শিডিউল সুবিধা)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(scheduleSlots) { slot ->
                                FilterChip(
                                    selected = uiState.scheduleSlotBn == slot,
                                    onClick = { onSetScheduleSlot(slot) },
                                    label = { Text(slot) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                        selectedLabelColor = Color.White,
                                    ),
                                    modifier = Modifier.minimumInteractiveComponentSize(),
                                )
                            }
                        }
                    }

                    // Group Order & Bill Splitter
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Filled.Groups,
                                        contentDescription = null,
                                        tint = Color(0xFF0284C7),
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "গ্রুপ অর্ডার ও বিল স্প্লিট",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(onClick = { onSetGroupCount(uiState.groupSplitCount - 1) }) {
                                            Icon(Icons.Filled.Remove, contentDescription = "সদস্য কমান")
                                        }
                                        Text(
                                            text = "${uiState.groupSplitCount.toBanglaNumber()} জন",
                                            fontWeight = FontWeight.Bold,
                                        )
                                        IconButton(onClick = { onSetGroupCount(uiState.groupSplitCount + 1) }) {
                                            Icon(Icons.Filled.Add, contentDescription = "সদস্য বাড়ান")
                                        }
                                    }
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    OutlinedTextField(
                                        value = memberName,
                                        onValueChange = { memberName = it },
                                        placeholder = { Text("বন্ধুর নাম যোগ করুন...") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f),
                                    )
                                    OutlinedButton(
                                        onClick = {
                                            onAddGroupMember(memberName)
                                            memberName = ""
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                    ) {
                                        Text("যোগ")
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "সদস্য: ${uiState.groupMembers.joinToString(", ")}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                if (uiState.groupSplitCount > 1) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "জনপ্রতি বিল: ${perPerson.toBanglaTaka()} (${uiState.groupSplitCount.toBanglaNumber()} জনে ভাগ)",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color(0xFF0284C7),
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }
                    }

                    // Promo Voucher
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.LocalOffer, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.tertiary)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "প্রোমো ভাউচার",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = voucherInput,
                                onValueChange = { voucherInput = it.uppercase() },
                                placeholder = { Text("যেমন: DESHI64") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f),
                            )
                            Button(
                                onClick = {
                                    if (uiState.appliedVoucher != null && voucherInput == uiState.appliedVoucher.code) {
                                        onClearVoucher()
                                        voucherInput = ""
                                    } else {
                                        onApplyVoucher(voucherInput, subtotal)
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                            ) {
                                Text(if (uiState.appliedVoucher != null && voucherInput == uiState.appliedVoucher.code) "বাদ" else "প্রয়োগ")
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(DeshiCatalog.vouchers) { v ->
                                FilterChip(
                                    selected = uiState.appliedVoucher?.code == v.code,
                                    onClick = {
                                        voucherInput = v.code
                                        onApplyVoucher(v.code, subtotal)
                                    },
                                    label = { Text("${v.code} • ${v.subtitleBn}") },
                                    modifier = Modifier.minimumInteractiveComponentSize(),
                                )
                            }
                        }
                    }

                    // Payment Method
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Payment, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "পেমেন্ট পদ্ধতি",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(PaymentMethod.entries) { method ->
                                FilterChip(
                                    selected = uiState.paymentMethod == method,
                                    onClick = { onSetPaymentMethod(method) },
                                    label = { Text(method.labelBn) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.secondary,
                                        selectedLabelColor = Color.White,
                                    ),
                                    modifier = Modifier.minimumInteractiveComponentSize(),
                                )
                            }
                        }
                    }

                    // Bill Summary
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(14.dp),
                            ) {
                                BillRow("খাবারের মোট মূল্য", subtotal.toBanglaTaka())
                                BillRow(
                                    "ডেলিভারি চার্জ (${uiState.deliveryMode.labelBn})",
                                    if (deliveryFee == 0) "ফ্রি!" else deliveryFee.toBanglaTaka(),
                                    valueColor = if (deliveryFee == 0) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface,
                                )
                                if (discountAmount > 0) {
                                    BillRow(
                                        "ভাউচার ছাড় (${uiState.appliedVoucher?.code ?: ""})",
                                        "-${discountAmount.toBanglaTaka()}",
                                        valueColor = MaterialTheme.colorScheme.secondary,
                                    )
                                }
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text("সর্বমোট প্রদেয়", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = grandTotal.toBanglaTaka(),
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = onPlaceOrder,
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("place_order_button"),
                ) {
                    Text(
                        text = "অর্ডার নিশ্চিত করুন • ${grandTotal.toBanglaTaka()}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun BillRow(
    label: String,
    value: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = valueColor,
        )
    }
}
