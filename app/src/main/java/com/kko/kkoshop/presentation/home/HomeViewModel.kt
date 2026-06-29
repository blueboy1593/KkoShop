package com.kko.kkoshop.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kko.kkoshop.data.config.RemoteConfigStore
import com.kko.kkoshop.di.SessionTracker
import com.kko.kkoshop.domain.usecase.GetHomeFeedUseCase
import com.kko.kkoshop.domain.usecase.ObserveCartCountUseCase
import com.kko.kkoshop.startup.StartupTrace
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * MVVM ViewModel. Note it holds NO reference to any View — it only exposes [state].
 *
 * Injected dependencies span three Hilt components, demonstrating scope variety:
 *  - [GetHomeFeedUseCase]     → @ViewModelScoped (ViewModelComponent)
 *  - [SessionTracker]         → @ActivityRetainedScoped (parent component, survives rotation)
 *  - [RemoteConfigStore]      → @Singleton (SingletonComponent)
 */
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getHomeFeed: GetHomeFeedUseCase,
    observeCartCount: ObserveCartCountUseCase,
    private val sessionTracker: SessionTracker,
    remoteConfigStore: RemoteConfigStore,
) : ViewModel() {

    private val _state = MutableStateFlow(
        HomeUiState(startupTrace = StartupTrace.snapshot()),
    )
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    init {
        loadFeed()

        viewModelScope.launch {
            observeCartCount().collect { count ->
                _state.update { it.copy(cartCount = count) }
            }
        }

        viewModelScope.launch {
            remoteConfigStore.config.collect { config ->
                _state.update {
                    it.copy(
                        promoSeason = config.promoSeason,
                        blurBannerEnabled = config.blurBannerEnabled,
                    )
                }
            }
        }
    }

    private fun loadFeed() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            val feed = getHomeFeed()
            _state.update {
                it.copy(isLoading = false, banners = feed.banners, products = feed.products)
            }
        }
    }

    fun onProductViewed(productId: String) {
        sessionTracker.markViewed(productId)
    }
}
