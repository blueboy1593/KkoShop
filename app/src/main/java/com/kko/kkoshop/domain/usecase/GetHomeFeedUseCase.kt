package com.kko.kkoshop.domain.usecase

import com.kko.kkoshop.domain.model.HomeFeed
import com.kko.kkoshop.domain.repository.ProductRepository
import dagger.hilt.android.scopes.ViewModelScoped
import javax.inject.Inject

/**
 * Single business action: assemble the home feed.
 *
 * Demonstrates the UseCase conventions from the resume Q&A:
 *  - one responsibility, depends only on a Repository *interface*
 *  - dependency injected via constructor
 *  - invoked through `operator fun invoke()`
 *
 * Scoped to @ViewModelScoped purely to showcase the ViewModelComponent — a fresh
 * instance lives as long as the owning ViewModel.
 */
@ViewModelScoped
class GetHomeFeedUseCase @Inject constructor(
    private val repository: ProductRepository,
) {
    suspend operator fun invoke(): HomeFeed = HomeFeed(
        banners = repository.getBanners(),
        products = repository.getProducts(),
    )
}
