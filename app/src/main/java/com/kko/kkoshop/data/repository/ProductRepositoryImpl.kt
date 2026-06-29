package com.kko.kkoshop.data.repository

import android.util.Log
import com.kko.kkoshop.data.datasource.ProductLocalDataSource
import com.kko.kkoshop.data.remote.ProductRemoteDataSource
import com.kko.kkoshop.di.IoDispatcher
import com.kko.kkoshop.domain.model.Banner
import com.kko.kkoshop.domain.model.Product
import com.kko.kkoshop.domain.repository.ProductRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Decides where data comes from. The Repository is exactly the layer that gets to make
 * the "remote vs local" call — neither the UseCase nor the ViewModel know a network
 * exists.
 *
 * Products are fetched from the real API and, on any failure, fall back to the bundled
 * local catalog (defensive design: a network blip degrades gracefully instead of showing
 * an empty screen). Banners stay local since the API has none. The latest successful
 * remote result is cached so product detail lookups stay consistent with the grid.
 */
@Singleton
class ProductRepositoryImpl @Inject constructor(
    private val remote: ProductRemoteDataSource,
    private val local: ProductLocalDataSource,
    @IoDispatcher private val io: CoroutineDispatcher,
) : ProductRepository {

    @Volatile
    private var cachedProducts: List<Product> = emptyList()

    override suspend fun getBanners(): List<Banner> = withContext(io) {
        local.banners()
    }

    override suspend fun getProducts(): List<Product> = withContext(io) {
        val products = runCatching { remote.products(limit = 20) }
            .onFailure { Log.w("ProductRepository", "Remote fetch failed, using local", it) }
            .getOrElse { local.products() }
        cachedProducts = products
        products
    }

    override suspend fun getProduct(id: String): Product? = withContext(io) {
        cachedProducts.firstOrNull { it.id == id }
            ?: getProducts().firstOrNull { it.id == id }
    }
}
