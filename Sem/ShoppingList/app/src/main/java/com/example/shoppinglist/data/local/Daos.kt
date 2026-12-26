package com.example.shoppinglist.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ShoppingListDao {
    @Query(
        "SELECT l.id AS id, l.name AS name, " +
            "(SELECT COUNT(*) FROM shop_items i WHERE i.listId = l.id) AS itemCount " +
            "FROM shopping_lists l ORDER BY l.createdAt DESC"
    )
    fun observeSummaries(): Flow<List<ListSummary>>

    @Query("SELECT * FROM shopping_lists WHERE id = :id")
    fun observeList(id: Long): Flow<ShoppingListEntity?>

    @Insert
    suspend fun insert(list: ShoppingListEntity): Long

    @Query("DELETE FROM shopping_lists WHERE id = :id")
    suspend fun delete(id: Long)
}

@Dao
interface ShopItemDao {
    @Query("SELECT * FROM shop_items WHERE listId = :listId ORDER BY bought ASC, id DESC")
    fun observeItems(listId: Long): Flow<List<ShopItemEntity>>

    @Query("SELECT * FROM shop_items WHERE id = :id")
    suspend fun getItem(id: Long): ShopItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: ShopItemEntity)

    @Update
    suspend fun update(item: ShopItemEntity)

    @Delete
    suspend fun delete(item: ShopItemEntity)

    @Query("UPDATE shop_items SET bought = :bought WHERE id = :id")
    suspend fun setBought(id: Long, bought: Boolean)
}

@Dao
interface ProductDao {
    @Query("SELECT * FROM products ORDER BY title")
    fun observeAll(): Flow<List<ProductEntity>>

    @Query("SELECT MAX(fetchedAt) FROM products")
    suspend fun lastFetchedAt(): Long?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(products: List<ProductEntity>)

    @Query("DELETE FROM products")
    suspend fun clear()

    /** Атомарная замена кэша, чтобы UI никогда не видел пустую таблицу посреди обновления. */
    @Transaction
    suspend fun replaceAll(products: List<ProductEntity>) {
        clear()
        insertAll(products)
    }
}
