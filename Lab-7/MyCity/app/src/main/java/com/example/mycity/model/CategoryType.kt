package com.example.mycity.model

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.LocalMall
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.mycity.R

enum class CategoryType(@StringRes val titleRes: Int, val icon: ImageVector) {
    CoffeeShops(R.string.category_coffee, Icons.Default.LocalCafe),
    Restaurants(R.string.category_restaurants, Icons.Default.Restaurant),
    Parks(R.string.category_parks, Icons.Default.Park),
    Cinemas(R.string.category_cinemas, Icons.Default.Movie),
    ShoppingMalls(R.string.category_malls, Icons.Default.LocalMall)
}
