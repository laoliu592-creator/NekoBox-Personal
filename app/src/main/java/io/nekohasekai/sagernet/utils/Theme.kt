package io.nekohasekai.sagernet.utils

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import io.nekohasekai.sagernet.R

/** Fixed light appearance for the Sora brand UI. */
object Theme {
    fun apply(context: Context) {
        context.setTheme(R.style.Theme_SagerNet)
    }

    fun applyDialog(context: Context) {
        context.setTheme(R.style.Theme_SagerNet_Dialog)
    }

    fun getNightMode(): Int = AppCompatDelegate.MODE_NIGHT_NO

    fun getNightMode(mode: Int): Int = AppCompatDelegate.MODE_NIGHT_NO

    fun usingNightMode(): Boolean = false

    fun applyNightTheme() {
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
    }
}
