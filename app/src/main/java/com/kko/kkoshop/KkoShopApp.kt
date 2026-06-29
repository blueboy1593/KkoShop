package com.kko.kkoshop

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * @HiltAndroidApp generates the SingletonComponent and the application-level DI container.
 * Note there is no manual initialization code here: app startup work lives in
 * App Startup Initializers, discovered via the InitializationProvider in the manifest.
 */
@HiltAndroidApp
class KkoShopApp : Application()
