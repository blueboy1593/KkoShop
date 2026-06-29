package com.kko.kkoshop.presentation.detail

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import com.kko.kkoshop.databinding.ActivityProductDetailBinding
import com.kko.kkoshop.domain.model.Product
import com.kko.kkoshop.util.toWon
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * MVP View. Owns the Presenter's lifecycle explicitly (attach in onCreate, detach in
 * onDestroy). The Presenter is Hilt field-injected from the ActivityComponent.
 */
@AndroidEntryPoint
class ProductDetailActivity : AppCompatActivity(), ProductDetailContract.View {

    @Inject lateinit var presenter: ProductDetailContract.Presenter

    private lateinit var binding: ActivityProductDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProductDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.backButton.setOnClickListener { finish() }
        binding.addToCartButton.setOnClickListener { presenter.onAddToCart() }

        presenter.attach(this)
        presenter.load(requireNotNull(intent.getStringExtra(EXTRA_PRODUCT_ID)))
    }

    override fun onDestroy() {
        presenter.detach()
        super.onDestroy()
    }

    override fun showProduct(product: Product) {
        binding.thumbnail.setBackgroundColor(product.accentColor)
        binding.category.text = product.category
        binding.title.text = product.title
        binding.price.text = product.price.toWon()
        binding.rating.text = "★ ${product.rating}  ·  리뷰 ${product.reviewCount}개"
        binding.rocketBadge.isVisible = product.rocket
    }

    override fun showCartCount(count: Int) {
        binding.addToCartButton.text = if (count > 0) "장바구니 담기 ($count)" else "장바구니 담기"
    }

    override fun showNotFound() {
        Toast.makeText(this, "상품을 찾을 수 없어요", Toast.LENGTH_SHORT).show()
        finish()
    }

    companion object {
        private const val EXTRA_PRODUCT_ID = "extra_product_id"

        fun intent(context: Context, productId: String): Intent =
            Intent(context, ProductDetailActivity::class.java)
                .putExtra(EXTRA_PRODUCT_ID, productId)
    }
}
