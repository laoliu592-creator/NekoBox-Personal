package io.nekohasekai.sagernet.utils

import android.content.Context
import io.nekohasekai.sagernet.R

/** Fixed light appearance for the Sora brand UI. */
object Theme {
    fun apply(context: Context) {
        context.setTheme(R.style.Theme_SagerNet)
    }

    fun applyDialog(context: Context) {
        context.setTheme(R.style.Theme_SagerNet_Dialog)
    }
}
