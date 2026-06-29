package com.kko.kkoshop.domain.model

data class CartLine(
    val product: Product,
    val quantity: Int,
) {
    val lineTotal: Int get() = product.price * quantity
}
