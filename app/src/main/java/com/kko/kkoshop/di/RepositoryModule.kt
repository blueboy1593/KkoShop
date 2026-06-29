package com.kko.kkoshop.di

import com.kko.kkoshop.data.repository.CartRepositoryImpl
import com.kko.kkoshop.data.repository.ProductRepositoryImpl
import com.kko.kkoshop.domain.repository.CartRepository
import com.kko.kkoshop.domain.repository.ProductRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Binds domain interfaces to their data-layer implementations. @Binds is preferred over
 * @Provides for interface→impl wiring: it generates no factory body and is verified at
 * compile time.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindProductRepository(impl: ProductRepositoryImpl): ProductRepository

    @Binds
    @Singleton
    abstract fun bindCartRepository(impl: CartRepositoryImpl): CartRepository
}
