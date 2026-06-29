package com.kko.kkoshop.presentation.home.adapter

import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.kko.kkoshop.databinding.ItemBannerBinding
import com.kko.kkoshop.domain.model.Banner

/**
 * ViewPager2 adapter for the promo banner carousel. ViewPager2 is itself a RecyclerView,
 * so this is a plain RecyclerView.Adapter.
 */
class BannerAdapter(
    private val items: List<Banner>,
) : RecyclerView.Adapter<BannerAdapter.BannerViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BannerViewHolder {
        val binding = ItemBannerBinding.inflate(
            LayoutInflater.from(parent.context), parent, false,
        )
        return BannerViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BannerViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    class BannerViewHolder(
        private val binding: ItemBannerBinding,
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(banner: Banner) {
            binding.bannerTitle.text = banner.title
            binding.bannerSubtitle.text = banner.subtitle
            binding.bannerCard.background = GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(banner.colorStart, banner.colorEnd),
            ).apply { cornerRadius = binding.root.resources.displayMetrics.density * 16 }
        }
    }
}
