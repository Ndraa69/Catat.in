package com.indra.catatin.util

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Work
import androidx.compose.ui.graphics.vector.ImageVector

object CategoryIconMapper {

    val pilihanIkonKustom: List<Pair<String, ImageVector>> = listOf(
        "category" to Icons.Rounded.Category,
        "restaurant" to Icons.Rounded.Restaurant,
        "directions_bus" to Icons.Rounded.DirectionsBus,
        "shopping_bag" to Icons.Rounded.ShoppingBag,
        "receipt_long" to Icons.Rounded.ReceiptLong,
        "movie" to Icons.Rounded.Movie,
        "school" to Icons.Rounded.School,
        "home" to Icons.Rounded.Home,
        "favorite" to Icons.Rounded.Favorite,
        "payments" to Icons.Rounded.Payments,
        "card_giftcard" to Icons.Rounded.CardGiftcard,
        "work" to Icons.Rounded.Work,
        "wallet" to Icons.Rounded.AccountBalanceWallet
    )

    fun getIcon(key: String): ImageVector {
        return pilihanIkonKustom.firstOrNull { it.first == key }?.second
            ?: Icons.Rounded.Category
    }
}