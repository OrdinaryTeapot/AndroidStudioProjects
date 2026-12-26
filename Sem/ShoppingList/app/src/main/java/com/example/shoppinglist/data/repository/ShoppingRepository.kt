package com.example.shoppinglist.data.repository

import com.example.shoppinglist.data.local.ListSummary
import com.example.shoppinglist.data.local.ShopItemDao
import com.example.shoppinglist.data.local.ShopItemEntity
import com.example.shoppinglist.data.local.ShoppingListDao
import com.example.shoppinglist.data.local.ShoppingListEntity
import kotlinx.coroutines.flow.Flow

/** Единственный источник данных о списках и товарах (локальная БД). */
interface ShoppingRepository {
    fun observeLists(): Flow<List<ListSummary>>
    fun observeList(id: Long): Flow<ShoppingListEntity?>
    fun observeItems(listId: Long): Flow<List<ShopItemEntity>>
    suspend fun getItem(id: Long): ShopItemEntity?
    suspend fun createList(name: String): Long
    suspend fun deleteList(id: Long)
    suspend fun saveItem(item: ShopItemEntity)
    suspend fun deleteItem(item: ShopItemEntity)
    suspend fun setBought(id: Long, bought: Boolean)
}

class OfflineShoppingRepository(
    private val listDao: ShoppingListDao,
    private val itemDao: ShopItemDao
) : ShoppingRepository {
    override fun observeLists() = listDao.observeSummaries()
    override fun observeList(id: Long) = listDao.observeList(id)
    override fun observeItems(listId: Long) = itemDao.observeItems(listId)
    override suspend fun getItem(id: Long) = itemDao.getItem(id)
    override suspend fun createList(name: String) = listDao.insert(ShoppingListEntity(name = name))
    override suspend fun deleteList(id: Long) = listDao.delete(id)
    // id == 0 -> autoGenerate создаст новую запись; иначе REPLACE обновит существующую
    override suspend fun saveItem(item: ShopItemEntity) = itemDao.insert(item)
    override suspend fun deleteItem(item: ShopItemEntity) = itemDao.delete(item)
    override suspend fun setBought(id: Long, bought: Boolean) = itemDao.setBought(id, bought)
}
