package com.kko.kkoshop.domain.repository

import com.kko.kkoshop.domain.model.Banner
import com.kko.kkoshop.domain.model.Product

/**
 * Domain-facing abstraction over product data. The domain layer only knows this
 * interface; whether data comes from network or local is the data layer's secret.
 */
interface ProductRepository {
    suspend fun getBanners(): List<Banner>
    suspend fun getProducts(): List<Product>
    suspend fun getProduct(id: String): Product?
}
