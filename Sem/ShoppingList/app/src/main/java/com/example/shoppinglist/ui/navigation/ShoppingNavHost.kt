package com.example.shoppinglist.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.shoppinglist.ui.home.HomeScreen
import com.example.shoppinglist.ui.item.ItemScreen
import com.example.shoppinglist.ui.products.ProductsScreen
import com.example.shoppinglist.ui.shoplist.ShopListScreen

@Composable
fun ShoppingNavHost() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = HomeRoute) {
        composable<HomeRoute> {
            HomeScreen(onOpenList = { navController.navigate(ShopListRoute(it)) })
        }
        composable<ShopListRoute> {
            ShopListScreen(
                onBack = { navController.popBackStack() },
                onAddItem = { navController.navigate(ItemRoute(listId = it)) },
                onEditItem = { listId, itemId -> navController.navigate(ItemRoute(listId, itemId)) }
            )
        }
        composable<ItemRoute> { entry ->
            val handle = entry.savedStateHandle
            val title by handle.getStateFlow<String?>(PickedProduct.KEY_TITLE, null)
                .collectAsStateWithLifecycle()
            val description by handle.getStateFlow<String?>(PickedProduct.KEY_DESCRIPTION, null)
                .collectAsStateWithLifecycle()
            ItemScreen(
                onBack = { navController.popBackStack() },
                onPickFromCatalog = { navController.navigate(ProductsRoute) },
                pickedProduct = title?.let { it to description.orEmpty() },
                onPickedConsumed = {
                    handle[PickedProduct.KEY_TITLE] = null
                    handle[PickedProduct.KEY_DESCRIPTION] = null
                }
            )
        }
        composable<ProductsRoute> {
            ProductsScreen(
                onBack = { navController.popBackStack() },
                onProductPicked = { title, description ->
                    // Возвращаем результат в карточку товара и закрываем каталог
                    navController.previousBackStackEntry?.savedStateHandle?.apply {
                        set(PickedProduct.KEY_DESCRIPTION, description)
                        set(PickedProduct.KEY_TITLE, title)
                    }
                    navController.popBackStack()
                }
            )
        }
    }
}
