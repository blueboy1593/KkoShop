package com.kko.kkoshop.di

import android.os.SystemClock
import dagger.hilt.android.scopes.ActivityRetainedScoped
import javax.inject.Inject

/**
 * Lives in the ActivityRetainedComponent: created once per Activity and — crucially —
 * survives configuration changes (rotation), the same lifetime as a ViewModel.
 * Used to remember which products were viewed during this browsing session.
 */
@ActivityRetainedScoped
class SessionTracker @Inject constructor() {

    val sessionStartedRealtimeMs: Long = SystemClock.elapsedRealtime()
    private val viewedProductIds = linkedSetOf<String>()

    fun markViewed(productId: String) {
        viewedProductIds.add(productId)
    }

    fun viewedCount(): Int = viewedProductIds.size
}
