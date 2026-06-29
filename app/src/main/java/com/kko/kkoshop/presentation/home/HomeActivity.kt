package com.kko.kkoshop.presentation.home

import android.animation.ArgbEvaluator
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.GridLayoutManager
import androidx.viewpager2.widget.ViewPager2
import com.kko.kkoshop.databinding.ActivityHomeBinding
import com.kko.kkoshop.domain.model.Banner
import com.kko.kkoshop.domain.model.Product
import com.kko.kkoshop.presentation.detail.ProductDetailActivity
import com.kko.kkoshop.presentation.home.adapter.BannerAdapter
import com.kko.kkoshop.presentation.home.adapter.ProductAdapter
import com.kko.kkoshop.presentation.settings.SettingsActivity
import com.kko.kkoshop.startup.StartupTrace
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

/**
 * MVVM View. Renders [HomeUiState] and forwards user events to [HomeViewModel].
 * @AndroidEntryPoint is mandatory for field/by-viewModels Hilt injection — omitting it
 * is the classic runtime crash from the Hilt-migration story.
 */
@AndroidEntryPoint
class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding
    private val viewModel: HomeViewModel by viewModels()

    private val argb = ArgbEvaluator()
    private var banners: List<Banner> = emptyList()

    private val productAdapter = ProductAdapter(onClick = ::openDetail)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupBannerPager()
        setupProductGrid()
        setupToolbar()
        renderStartupTrace()
        observeState()
    }

    private fun setupBannerPager() {
        binding.bannerPager.offscreenPageLimit = 1
        binding.blurBackdrop.backendName.let { binding.blurBackendLabel.text = "Blur: $it" }

        binding.bannerPager.registerOnPageChangeCallback(
            object : ViewPager2.OnPageChangeCallback() {
                override fun onPageScrolled(
                    position: Int,
                    positionOffset: Float,
                    positionOffsetPixels: Int,
                ) {
                    if (banners.isEmpty()) return
                    val current = banners[position]
                    val next = banners[(position + 1).coerceAtMost(banners.lastIndex)]
                    // Cross-fade the blurred backdrop using the pager's scroll offset —
                    // the precise reason ViewPager2 was chosen over RecyclerView+SnapHelper.
                    val start = argb.evaluate(positionOffset, current.colorStart, next.colorStart) as Int
                    val end = argb.evaluate(positionOffset, current.colorEnd, next.colorEnd) as Int
                    binding.blurBackdrop.setBannerColors(start, end)
                }

                override fun onPageSelected(position: Int) {
                    binding.pageIndicator.text = "${position + 1} / ${banners.size}"
                }
            },
        )
    }

    private fun setupProductGrid() {
        binding.productGrid.layoutManager = GridLayoutManager(this, 2)
        binding.productGrid.adapter = productAdapter
        binding.productGrid.isNestedScrollingEnabled = false
    }

    private fun setupToolbar() {
        binding.cartButton.setOnClickListener {
            Toast.makeText(this, "장바구니에 ${viewModel.state.value.cartCount}개 담겨 있어요", Toast.LENGTH_SHORT).show()
        }
        binding.settingsButton.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
    }

    private fun observeState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect(::render)
            }
        }
    }

    private fun render(state: HomeUiState) {
        binding.progress.isVisible = state.isLoading
        binding.cartBadge.isVisible = state.cartCount > 0
        binding.cartBadge.text = state.cartCount.toString()
        binding.promoChip.text = "${state.promoSeason} 기획전"

        // Feature flag from App Startup's seeded RemoteConfig.
        binding.blurBackdrop.isVisible = state.blurBannerEnabled

        if (banners != state.banners) {
            banners = state.banners
            binding.bannerPager.adapter = BannerAdapter(banners)
            if (banners.isNotEmpty()) {
                binding.pageIndicator.text = "1 / ${banners.size}"
                binding.blurBackdrop.setBannerColors(banners[0].colorStart, banners[0].colorEnd)
                // After the first frame (≈ TTI) lift the blur from cheap mode to 60fps.
                binding.blurBackdrop.post { binding.blurBackdrop.setHighQuality(true) }
            }
        }

        productAdapter.submitList(state.products)
    }

    private fun renderStartupTrace() {
        val entries = StartupTrace.snapshot()
        binding.startupTrace.text = if (entries.isEmpty()) {
            "App Startup: (no trace)"
        } else {
            buildString {
                append("App Startup 실행 순서 (topological):\n")
                entries.forEachIndexed { index, e ->
                    val tag = if (e.kind == StartupTrace.Kind.DEPENDENT) "dependent" else "independent"
                    append("${index + 1}. ${e.name}  [$tag] +${e.atElapsedMs}ms\n")
                }
            }.trimEnd()
        }
    }

    private fun openDetail(product: Product) {
        viewModel.onProductViewed(product.id)
        startActivity(ProductDetailActivity.intent(this, product.id))
    }
}
