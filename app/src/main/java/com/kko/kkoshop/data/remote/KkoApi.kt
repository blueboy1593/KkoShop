package com.kko.kkoshop.data.remote

import com.kko.kkoshop.data.remote.dto.ProductListResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Retrofit service for the public DummyJSON commerce API.
 * `suspend` functions integrate directly with coroutines — no callbacks, no RxJava.
 */
interface KkoApi {

    @GET("products")
    suspend fun getProducts(
        @Query("limit") limit: Int = 20,
        @Query("select") select: String = "title,price,category,rating,stock,thumbnail",
    ): ProductListResponseDto

    companion object {
        const val BASE_URL = "https://dummyjson.com/"
    }
}
