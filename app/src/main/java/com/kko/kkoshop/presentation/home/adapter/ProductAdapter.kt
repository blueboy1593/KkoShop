package com.kko.kkoshop.presentation.home.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.kko.kkoshop.databinding.ItemProductBinding
import com.kko.kkoshop.domain.model.Product
import com.kko.kkoshop.util.toWon

class ProductAdapter(
    private val onClick: (Product) -> Unit,
) : ListAdapter<Product, ProductAdapter.ProductViewHolder>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val binding = ItemProductBinding.inflate(
            LayoutInflater.from(parent.context), parent, false,
        )
        return ProductViewHolder(binding, onClick)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class ProductViewHolder(
        private val binding: ItemProductBinding,
        private val onClick: (Product) -> Unit,
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(product: Product) {
            binding.thumbnail.setBackgroundColor(product.accentColor)
            binding.title.text = product.title
            binding.price.text = product.price.toWon()
            binding.rating.text = "★ ${product.rating}  (${product.reviewCount})"
            binding.rocketBadge.visibility = if (product.rocket) View.VISIBLE else View.GONE
            binding.root.setOnClickListener { onClick(product) }
        }
    }

    private companion object {
        val DIFF = object : DiffUtil.ItemCallback<Product>() {
            override fun areItemsTheSame(old: Product, new: Product) = old.id == new.id
            override fun areContentsTheSame(old: Product, new: Product) = old == new
        }
    }
}
