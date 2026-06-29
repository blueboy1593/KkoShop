package com.kko.kkoshop.domain.model

/** A promotional banner shown in the home ViewPager2 carousel. */
data class Banner(
    val id: String,
    val title: String,
    val subtitle: String,
    val colorStart: Int,
    val colorEnd: Int,
)
