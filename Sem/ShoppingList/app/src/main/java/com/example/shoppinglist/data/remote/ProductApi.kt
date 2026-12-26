package com.example.shoppinglist.data.remote

import kotlinx.serialization.Serializable
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

@Serializable
data class ProductDto(
    val id: Long,
    val title: String,
    val description: String = "",
    val thumbnail: String = ""
)

@Serializable
data class ProductsResponse(val products: List<ProductDto>)

interface ProductApi {
    @GET("products/category/{category}")
    suspend fun getProducts(
        @Path("category") category: String = "groceries",
        @Query("limit") limit: Int = 100,
        @Query("select") select: String = "title,description,thumbnail"
    ): ProductsResponse

    companion object {
        const val BASE_URL = "https://dummyjson.com/"
    }
}
