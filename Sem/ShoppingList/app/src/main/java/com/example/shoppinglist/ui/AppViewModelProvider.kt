package com.example.shoppinglist.ui

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.shoppinglist.AppContainer
import com.example.shoppinglist.ShoppingApplication
import com.example.shoppinglist.ui.home.HomeViewModel
import com.example.shoppinglist.ui.item.ItemViewModel
import com.example.shoppinglist.ui.products.ProductsViewModel
import com.example.shoppinglist.ui.shoplist.ShopListViewModel
import androidx.lifecycle.createSavedStateHandle

object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer { HomeViewModel(container().shoppingRepository) }
        initializer { ShopListViewModel(createSavedStateHandle(), container().shoppingRepository) }
        initializer {
            ItemViewModel(createSavedStateHandle(), container().shoppingRepository)
        }
        initializer { ProductsViewModel(container().productRepository) }
    }
}

private fun CreationExtras.container(): AppContainer =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as ShoppingApplication).container
