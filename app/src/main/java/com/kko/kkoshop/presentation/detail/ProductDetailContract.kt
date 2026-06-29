package com.kko.kkoshop.presentation.detail

import com.kko.kkoshop.domain.model.Product

/**
 * Classic MVP contract — deliberately different from the Home screen's MVVM so the two
 * patterns can be compared side by side.
 *
 * In MVP the Presenter calls *into* a View interface (bidirectional), and its lifecycle
 * is managed by hand via attach()/detach(). Contrast with MVVM, where the ViewModel only
 * exposes state and never knows about the View.
 */
interface ProductDetailContract {

    interface View {
        fun showProduct(product: Product)
        fun showCartCount(count: Int)
        fun showNotFound()
    }

    interface Presenter {
        fun attach(view: View)
        fun detach()
        fun load(productId: String)
        fun onAddToCart()
    }
}
