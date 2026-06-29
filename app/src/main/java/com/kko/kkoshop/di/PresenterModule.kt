package com.kko.kkoshop.di

import com.kko.kkoshop.presentation.detail.ProductDetailContract
import com.kko.kkoshop.presentation.detail.ProductDetailPresenter
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityComponent
import dagger.hilt.android.scopes.ActivityScoped

/**
 * Installed in the ActivityComponent (not Singleton): the Presenter and its
 * @ActivityScoped collaborators are tied to a single Activity's lifecycle.
 */
@Module
@InstallIn(ActivityComponent::class)
abstract class PresenterModule {

    @Binds
    @ActivityScoped
    abstract fun bindProductDetailPresenter(
        impl: ProductDetailPresenter,
    ): ProductDetailContract.Presenter
}
