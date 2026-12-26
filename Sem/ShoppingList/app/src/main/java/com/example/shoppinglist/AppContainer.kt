package com.example.shoppinglist

import android.content.Context
import com.example.shoppinglist.data.local.AppDatabase
import com.example.shoppinglist.data.remote.ProductApi
import com.example.shoppinglist.data.repository.CachedProductRepository
import com.example.shoppinglist.data.repository.OfflineShoppingRepository
import com.example.shoppinglist.data.repository.ProductRepository
import com.example.shoppinglist.data.repository.ShoppingRepository
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit

/** Ручной DI-контейнер (как в Inventory из курса Google). */
interface AppContainer {
    val shoppingRepository: ShoppingRepository
    val productRepository: ProductRepository
}

class AppDataContainer(context: Context) : AppContainer {
    private val database = AppDatabase.getDatabase(context)

    private val api: ProductApi by lazy {
        val json = Json { ignoreUnknownKeys = true }
        val okHttpClient = OkHttpClient.Builder()
            .connectTimeout(3, TimeUnit.SECONDS)
            .readTimeout(3, TimeUnit.SECONDS)
            .build()

        Retrofit.Builder()
            .baseUrl(ProductApi.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(ProductApi::class.java)
    }

    override val shoppingRepository: ShoppingRepository by lazy {
        OfflineShoppingRepository(database.shoppingListDao(), database.shopItemDao())
    }
    override val productRepository: ProductRepository by lazy {
        CachedProductRepository(api, database.productDao())
    }
}
