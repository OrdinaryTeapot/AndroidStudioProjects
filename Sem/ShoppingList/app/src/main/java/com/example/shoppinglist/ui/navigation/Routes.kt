package com.example.shoppinglist.ui.navigation

import kotlinx.serialization.Serializable

/** Типизированные маршруты Navigation Compose. */
@Serializable object HomeRoute
@Serializable data class ShopListRoute(val listId: Long)
@Serializable data class ItemRoute(val listId: Long, val itemId: Long = 0L)
@Serializable object ProductsRoute

/** Ключи результата, который экран каталога передаёт в карточку товара. */
object PickedProduct {
    const val KEY_TITLE = "picked_title"
    const val KEY_DESCRIPTION = "picked_description"
}
