package com.kko.kkoshop.domain.usecase

import com.kko.kkoshop.domain.model.Product
import com.kko.kkoshop.domain.repository.ProductRepository
import javax.inject.Inject

class GetProductDetailUseCase @Inject constructor(
    private val repository: ProductRepository,
) {
    suspend operator fun invoke(productId: String): Product? =
        repository.getProduct(productId)
}
