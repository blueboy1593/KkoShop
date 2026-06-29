package com.kko.kkoshop.di

import javax.inject.Qualifier

/** Marks the IO-bound CoroutineDispatcher binding. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class IoDispatcher

/** Marks the CPU/default CoroutineDispatcher binding. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class DefaultDispatcher
