package com.example.ui

import kotlin.math.roundToInt

fun Int.toTaka(): String = "৳$this"

fun formatBanglaDigits(input: String): String {
    val map = mapOf(
        '0' to '০', '1' to '১', '2' to '২', '3' to '৩', '4' to '৪',
        '5' to '৫', '6' to '৬', '7' to '৭', '8' to '৮', '9' to '৯',
    )
    return input.map { map[it] ?: it }.joinToString("")
}

fun Int.toBanglaTaka(): String = "৳${formatBanglaDigits(this.toString())}"

fun Double.toRatingText(): String {
    val rounded = ((this * 10).roundToInt()) / 10.0
    return formatBanglaDigits(rounded.toString())
}

fun Int.toBanglaNumber(): String = formatBanglaDigits(this.toString())
