package com.kko.kkoshop.di

import android.content.Context
import android.widget.Toast
import dagger.hilt.android.qualifiers.ActivityContext
import dagger.hilt.android.scopes.ActivityScoped
import javax.inject.Inject

/**
 * Lives in the ActivityComponent and needs the Activity Context, so it cannot be
 * injected into a ViewModel — only into the Activity or an ActivityScoped collaborator
 * such as the MVP Presenter. Demonstrates @ActivityScoped + @ActivityContext.
 */
@ActivityScoped
class UiMessenger @Inject constructor(
    @ActivityContext private val context: Context,
) {
    fun toast(message: String) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }
}
