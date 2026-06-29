package com.kko.kkoshop

import com.kko.kkoshop.data.repository.CartRepositoryImpl
import com.kko.kkoshop.domain.model.Banner
import com.kko.kkoshop.domain.model.Product
import com.kko.kkoshop.domain.repository.ProductRepository
import com.kko.kkoshop.domain.usecase.AddToCartUseCase
import com.kko.kkoshop.domain.usecase.GetHomeFeedUseCase
import com.kko.kkoshop.domain.usecase.ObserveCartCountUseCase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Pure-JVM tests over the domain/data layers — exactly what the Hilt + MVVM migration
 * unlocked: constructor injection means we can verify logic with plain fakes, no static
 * mocking and no Android framework.
 */
class CartAndHomeFeedTest {

    private fun product(id: String, price: Int) =
        Product(id, "p$id", price, "cat", 4.5, 10, true, 0)

    private class FakeProductRepository(
        private val products: List<Product>,
    ) : ProductRepository {
        override suspend fun getBanners() = listOf(Banner("b", "t", "s", 0, 0))
        override suspend fun getProducts() = products
        override suspend fun getProduct(id: String) = products.firstOrNull { it.id == id }
    }

    @Test
    fun `home feed combines banners and products`() = runTest {
        val useCase = GetHomeFeedUseCase(FakeProductRepository(listOf(product("1", 100))))

        val feed = useCase()

        assertEquals(1, feed.banners.size)
        assertEquals(1, feed.products.size)
    }

    @Test
    fun `adding same product twice increments quantity and count`() = runTest {
        val cart = CartRepositoryImpl()
        val addToCart = AddToCartUseCase(cart)
        val observeCount = ObserveCartCountUseCase(cart)

        addToCart(product("1", 100))
        addToCart(product("1", 100))
        addToCart(product("2", 200))

        assertEquals(2, cart.lines.value.size)
        assertEquals(3, observeCount().first())
    }
}
