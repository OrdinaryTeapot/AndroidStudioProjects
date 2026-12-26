package com.example.mycity.data

import com.example.mycity.R
import com.example.mycity.model.CategoryType
import com.example.mycity.model.Place

object LocalPlacesDataProvider {
    val allPlaces = listOf(
        // Кофейни
        Place(1, CategoryType.CoffeeShops, R.string.coffee_1_name, R.string.coffee_1_addr, R.string.coffee_1_desc, R.drawable.coffee_1),
        Place(2, CategoryType.CoffeeShops, R.string.coffee_2_name, R.string.coffee_2_addr, R.string.coffee_2_desc, R.drawable.coffee_2),
        Place(3, CategoryType.CoffeeShops, R.string.coffee_3_name, R.string.coffee_3_addr, R.string.coffee_3_desc, R.drawable.coffee_3),

        // Рестораны
        Place(4, CategoryType.Restaurants, R.string.rest_1_name, R.string.rest_1_addr, R.string.rest_1_desc, R.drawable.rest_1),
        Place(5, CategoryType.Restaurants, R.string.rest_2_name, R.string.rest_2_addr, R.string.rest_2_desc, R.drawable.rest_2),
        Place(6, CategoryType.Restaurants, R.string.rest_3_name, R.string.rest_3_addr, R.string.rest_3_desc, R.drawable.rest_3),

        // Парки
        Place(7, CategoryType.Parks, R.string.park_1_name, R.string.park_1_addr, R.string.park_1_desc, R.drawable.park_1),
        Place(8, CategoryType.Parks, R.string.park_2_name, R.string.park_2_addr, R.string.park_2_desc, R.drawable.park_2),
        Place(9, CategoryType.Parks, R.string.park_3_name, R.string.park_3_addr, R.string.park_3_desc, R.drawable.park_3),

        // Кинотеатры
        Place(10, CategoryType.Cinemas, R.string.cinema_1_name, R.string.cinema_1_addr, R.string.cinema_1_desc, R.drawable.cinema_1),
        Place(11, CategoryType.Cinemas, R.string.cinema_2_name, R.string.cinema_2_addr, R.string.cinema_2_desc, R.drawable.cinema_2),
        Place(12, CategoryType.Cinemas, R.string.cinema_3_name, R.string.cinema_3_addr, R.string.cinema_3_desc, R.drawable.cinema_3),

        // Торговые центры
        Place(13, CategoryType.ShoppingMalls, R.string.mall_1_name, R.string.mall_1_addr, R.string.mall_1_desc, R.drawable.mall_1),
        Place(14, CategoryType.ShoppingMalls, R.string.mall_2_name, R.string.mall_2_addr, R.string.mall_2_desc, R.drawable.mall_2),
        Place(15, CategoryType.ShoppingMalls, R.string.mall_3_name, R.string.mall_3_addr, R.string.mall_3_desc, R.drawable.mall_3)
    )

    fun getPlacesByCategory(category: CategoryType): List<Place> {
        return allPlaces.filter { it.category == category }
    }
}
