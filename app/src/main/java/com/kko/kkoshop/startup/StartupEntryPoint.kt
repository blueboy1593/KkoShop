package com.kko.kkoshop.startup

import com.kko.kkoshop.data.config.RemoteConfigStore
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
 * App Startup Initializers cannot use @Inject. To reach Hilt-managed singletons we open
 * an EntryPoint into the SingletonComponent and pull them out with
 * EntryPointAccessors.fromApplication() — exactly the pattern described in the Q&A.
 */
@EntryPoint
@InstallIn(SingletonComponent::class)
interface StartupEntryPoint {
    fun remoteConfigStore(): RemoteConfigStore
}
