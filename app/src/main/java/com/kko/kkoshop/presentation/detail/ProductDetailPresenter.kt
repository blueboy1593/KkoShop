package com.kko.kkoshop.presentation.detail

import com.kko.kkoshop.di.UiMessenger
import com.kko.kkoshop.domain.model.Product
import com.kko.kkoshop.domain.usecase.AddToCartUseCase
import com.kko.kkoshop.domain.usecase.GetProductDetailUseCase
import com.kko.kkoshop.domain.usecase.ObserveCartCountUseCase
import dagger.hilt.android.scopes.ActivityScoped
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * @ActivityScoped: lives in the ActivityComponent, so it can receive the @ActivityScoped
 * [UiMessenger] (which itself needs the Activity Context). It reuses the very same
 * UseCases as the MVVM side — proof that the domain layer is presentation-agnostic.
 *
 * The Presenter holds a (nullable) View reference and owns its own CoroutineScope which
 * it tears down in detach(), the manual lifecycle management that MVVM removes.
 */
@ActivityScoped
class ProductDetailPresenter @Inject constructor(
    private val getProductDetail: GetProductDetailUseCase,
    private val addToCart: AddToCartUseCase,
    private val observeCartCount: ObserveCartCountUseCase,
    private val uiMessenger: UiMessenger,
) : ProductDetailContract.Presenter {

    private var view: ProductDetailContract.View? = null
    private var scope: CoroutineScope? = null
    private var loaded: Product? = null

    override fun attach(view: ProductDetailContract.View) {
        this.view = view
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
        this.scope = scope
        scope.launch {
            observeCartCount().collect { count -> this@ProductDetailPresenter.view?.showCartCount(count) }
        }
    }

    override fun detach() {
        scope?.cancel()
        scope = null
        view = null
    }

    override fun load(productId: String) {
        scope?.launch {
            val product = getProductDetail(productId)
            if (product == null) {
                view?.showNotFound()
            } else {
                loaded = product
                view?.showProduct(product)
            }
        }
    }

    override fun onAddToCart() {
        val product = loaded ?: return
        addToCart(product)
        uiMessenger.toast("${product.title} 담았어요")
    }
}
