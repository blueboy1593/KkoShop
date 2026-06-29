package com.kko.kkoshop.data.repository

import com.kko.kkoshop.data.datasource.ProductLocalDataSource
import com.kko.kkoshop.di.IoDispatcher
import com.kko.kkoshop.domain.model.Banner
import com.kko.kkoshop.domain.model.Product
import com.kko.kkoshop.domain.repository.ProductRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Decides where data comes from (here: the local source) and moves the work off the
 * main thread via the injected @IoDispatcher. The small delay() fakes network latency
 * so the loading state is visible.
 */
@Singleton
class ProductRepositoryImpl @Inject constructor(
    private val local: ProductLocalDataSource,
    @IoDispatcher private val io: CoroutineDispatcher,
) : ProductRepository {

    override suspend fun getBanners(): List<Banner> = withContext(io) {
        delay(150)
        local.banners()
    }

    override suspend fun getProducts(): List<Product> = withContext(io) {
        delay(250)
        local.products()
    }

    override suspend fun getProduct(id: String): Product? = withContext(io) {
        local.products().firstOrNull { it.id == id }
    }
}
