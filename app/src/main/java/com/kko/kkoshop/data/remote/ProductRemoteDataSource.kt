package com.kko.kkoshop.data.remote

import android.graphics.Color
import com.kko.kkoshop.domain.model.Product
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.roundToInt

/**
 * Calls the remote API and maps wire DTOs into domain models. This is the only place
 * that knows about [ProductDto] / KRW conversion / thumbnail handling. The app shows a
 * solid accent color instead of loading the network image, so no image library is
 * needed — the point here is the real HTTP + JSON round-trip.
 */
@Singleton
class ProductRemoteDataSource @Inject constructor(
    private val api: KkoApi,
) {
    suspend fun products(limit: Int = 20): List<Product> =
        api.getProducts(limit = limit).products.map { dto ->
            Product(
                id = "p${dto.id}",
                title = dto.title,
                // DummyJSON prices are small USD-ish numbers; present them as KRW.
                price = (dto.price * KRW_PER_USD).roundToInt(),
                category = dto.category,
                rating = (dto.rating * 10).roundToInt() / 10.0,
                reviewCount = dto.stock,
                rocket = dto.id % 3 != 0,
                accentColor = ACCENTS[dto.id % ACCENTS.size],
            )
        }

    private companion object {
        const val KRW_PER_USD = 1_300

        val ACCENTS = listOf(
            Color.parseColor("#FFE0B2"), Color.parseColor("#C8E6C9"),
            Color.parseColor("#BBDEFB"), Color.parseColor("#F8BBD0"),
            Color.parseColor("#D1C4E9"), Color.parseColor("#FFCCBC"),
        )
    }
}
