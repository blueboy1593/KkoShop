package com.kko.kkoshop.domain.model

/** Aggregate the home screen needs in a single shot. */
data class HomeFeed(
    val banners: List<Banner>,
    val products: List<Product>,
)
