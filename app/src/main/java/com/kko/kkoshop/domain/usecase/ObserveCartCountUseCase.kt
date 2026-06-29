package com.kko.kkoshop.domain.usecase

import com.kko.kkoshop.domain.repository.CartRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ObserveCartCountUseCase @Inject constructor(
    private val cartRepository: CartRepository,
) {
    operator fun invoke(): Flow<Int> =
        cartRepository.lines.map { lines -> lines.sumOf { it.quantity } }
}
