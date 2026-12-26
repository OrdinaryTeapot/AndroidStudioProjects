package com.example.shoppinglist.data.repository

import com.example.shoppinglist.data.local.ProductDao
import com.example.shoppinglist.data.local.ProductEntity
import com.example.shoppinglist.data.remote.ProductApi
import com.example.shoppinglist.domain.ErrorType
import com.example.shoppinglist.domain.Result
import kotlinx.coroutines.flow.Flow
import retrofit2.HttpException
import java.io.IOException

/**
 * Каталог товаров. Источник правды — Room.
 * Стратегия: «сначала кэш, потом сеть». UI всегда подписан на [products] (кэш),
 * а [refresh] обновляет кэш из сети, если он пуст или старше [CACHE_TTL_MS].
 */
interface ProductRepository {
    val products: Flow<List<ProductEntity>>
    suspend fun refresh(force: Boolean = false): Result<Unit>

    companion object {
        const val CACHE_TTL_MS = 10 * 60 * 1000L
    }
}

class CachedProductRepository(
    private val api: ProductApi,
    private val dao: ProductDao
) : ProductRepository {

    override val products: Flow<List<ProductEntity>> = dao.observeAll()

    override suspend fun refresh(force: Boolean): Result<Unit> {
        val last = dao.lastFetchedAt()
        val isFresh = last != null &&
            System.currentTimeMillis() - last < ProductRepository.CACHE_TTL_MS
        if (!force && isFresh) return Result.Success(Unit)

        return try {
            val now = System.currentTimeMillis()
            val entities = api.getProducts().products
                .filterNot { it.title in NON_FOOD_TITLES }
                .map {
                ProductEntity(it.id, it.title, it.description, it.thumbnail, now)
            }
            dao.replaceAll(entities)
            Result.Success(Unit)
        } catch (e: IOException) {
            Result.Error(ErrorType.NETWORK)
        } catch (e: HttpException) {
            Result.Error(ErrorType.SERVER, e.code())
        } catch (e: kotlinx.serialization.SerializationException) {
            Result.Error(ErrorType.UNKNOWN)
        } catch (e: Exception) {
            Result.Error(ErrorType.NETWORK)
        }
        // CancellationException намеренно не перехватываем — корутина должна отменяться штатно.
    }

    private companion object {
        /** В категории groceries API встречаются не-продукты — отфильтровываем. */
        val NON_FOOD_TITLES = setOf("Cat Food", "Dog Food", "Tissue Paper")
    }
}
