package com.kko.kkoshop.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Wire format returned by https://dummyjson.com/products .
 * DTOs live in the data layer only and never leak into domain/presentation — they are
 * mapped to domain [com.kko.kkoshop.domain.model.Product] by the remote data source.
 */
@Serializable
data class ProductListResponseDto(
    val products: List<ProductDto> = emptyList(),
    val total: Int = 0,
)

@Serializable
data class ProductDto(
    val id: Int,
    val title: String = "",
    val price: Double = 0.0,
    val category: String = "",
    val rating: Double = 0.0,
    val stock: Int = 0,
    @SerialName("thumbnail") val thumbnail: String = "",
)
