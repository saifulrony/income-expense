package com.saiful.cashflow.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

fun categoryIconFor(name: String, type: String): ImageVector {
    val lower = name.lowercase()
    return when {
        "salary" in lower || "wage" in lower -> Icons.Rounded.AccountBalanceWallet
        "freelance" in lower || "work" in lower -> Icons.Rounded.LaptopMac
        "business" in lower -> Icons.Rounded.BusinessCenter
        "invest" in lower || "stock" in lower -> Icons.Rounded.TrendingUp
        "food" in lower || "dining" in lower || "restaurant" in lower -> Icons.Rounded.Restaurant
        "transport" in lower || "fuel" in lower || "uber" in lower || "car" in lower -> Icons.Rounded.DirectionsCar
        "shop" in lower || "cloth" in lower -> Icons.Rounded.ShoppingBag
        "bill" in lower || "util" in lower || "electric" in lower || "internet" in lower -> Icons.Rounded.Bolt
        "health" in lower || "med" in lower || "doctor" in lower -> Icons.Rounded.Favorite
        "rent" in lower || "home" in lower || "house" in lower -> Icons.Rounded.Home
        "edu" in lower || "book" in lower -> Icons.Rounded.School
        "gift" in lower -> Icons.Rounded.CardGiftcard
        type == "income" -> Icons.Rounded.SouthWest
        else -> Icons.Rounded.NorthEast
    }
}

fun parseHexColor(hex: String?, fallback: Color): Color {
    if (hex.isNullOrBlank()) return fallback
    return try {
        Color(android.graphics.Color.parseColor(hex))
    } catch (_: Exception) {
        fallback
    }
}
