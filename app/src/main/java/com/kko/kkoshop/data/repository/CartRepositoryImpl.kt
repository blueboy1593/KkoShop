package com.kko.kkoshop.data.repository

import com.kko.kkoshop.domain.model.CartLine
import com.kko.kkoshop.domain.model.Product
import com.kko.kkoshop.domain.repository.CartRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

/**
 * In-memory cart shared across the whole process. Because it is @Singleton, the count
 * added from ProductDetailActivity is immediately reflected in HomeActivity's badge —
 * a concrete demonstration of @Singleton integrity from the Hilt migration story.
 */
@Singleton
class CartRepositoryImpl @Inject constructor() : CartRepository {

    private val _lines = MutableStateFlow<List<CartLine>>(emptyList())
    override val lines: StateFlow<List<CartLine>> = _lines.asStateFlow()

    override fun add(product: Product) {
        _lines.update { current ->
            val existing = current.firstOrNull { it.product.id == product.id }
            if (existing == null) {
                current + CartLine(product, 1)
            } else {
                current.map {
                    if (it.product.id == product.id) it.copy(quantity = it.quantity + 1) else it
                }
            }
        }
    }

    override fun clear() {
        _lines.value = emptyList()
    }
}
