package com.kko.kkoshop.domain.usecase

import com.kko.kkoshop.domain.model.Product
import com.kko.kkoshop.domain.repository.CartRepository
import javax.inject.Inject

class AddToCartUseCase @Inject constructor(
    private val cartRepository: CartRepository,
) {
    operator fun invoke(product: Product) = cartRepository.add(product)
}
