package com.kko.kkoshop.domain.repository

import com.kko.kkoshop.domain.model.CartLine
import com.kko.kkoshop.domain.model.Product
import kotlinx.coroutines.flow.StateFlow

/** App-wide cart state. A single instance is shared process-wide (@Singleton). */
interface CartRepository {
    val lines: StateFlow<List<CartLine>>
    fun add(product: Product)
    fun clear()
}
