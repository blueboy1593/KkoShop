package com.kko.kkoshop.domain.model

/**
 * A sellable item. [accentColor] is an ARGB int used as a placeholder "thumbnail"
 * so the toy app needs no network image loader.
 */
data class Product(
    val id: String,
    val title: String,
    val price: Int,
    val category: String,
    val rating: Double,
    val reviewCount: Int,
    val rocket: Boolean,
    val accentColor: Int,
)
