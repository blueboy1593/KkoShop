package com.kko.kkoshop.presentation.home

import com.kko.kkoshop.domain.model.Banner
import com.kko.kkoshop.domain.model.Product
import com.kko.kkoshop.startup.StartupTrace

/**
 * Single immutable UI state exposed by [HomeViewModel]. The View only observes this;
 * it never reaches back into the ViewModel's internals (one-way data flow).
 */
data class HomeUiState(
    val isLoading: Boolean = true,
    val banners: List<Banner> = emptyList(),
    val products: List<Product> = emptyList(),
    val cartCount: Int = 0,
    val promoSeason: String = "",
    val blurBannerEnabled: Boolean = true,
    val startupTrace: List<StartupTrace.Entry> = emptyList(),
)
