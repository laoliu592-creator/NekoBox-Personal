package io.nekohasekai.sagernet.widget

import android.annotation.SuppressLint
import android.content.Context
import android.text.format.Formatter
import android.util.AttributeSet
import android.widget.TextView
import androidx.appcompat.widget.TooltipCompat
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.whenStarted
import com.google.android.material.card.MaterialCardView
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.bg.BaseService
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.ktx.*
import io.nekohasekai.sagernet.ui.MainActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class StatsBar @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null,
) : MaterialCardView(context, attrs) {
    private lateinit var statusText: TextView
    private lateinit var txText: TextView
    private lateinit var rxText: TextView

    override fun onFinishInflate() {
        super.onFinishInflate()
        statusText = findViewById(R.id.status)
        txText = findViewById(R.id.tx)
        rxText = findViewById(R.id.rx)
        isClickable = true
        isFocusable = true
    }

    private fun setStatus(text: CharSequence) {
        statusText.text = text
        TooltipCompat.setTooltipText(this, text)
    }

    fun changeState(state: BaseService.State) {
        val activity = context as? MainActivity ?: return
        fun postWhenStarted(what: () -> Unit) = activity.lifecycleScope.launch(Dispatchers.Main) {
            delay(100L)
            activity.whenStarted { what() }
        }
        if (state == BaseService.State.Connected) {
            postWhenStarted { setStatus(app.getText(R.string.vpn_connected)) }
        } else {
            postWhenStarted {
                setStatus(context.getText(when (state) {
                    BaseService.State.Connecting -> R.string.connecting
                    BaseService.State.Stopping -> R.string.stopping
                    else -> R.string.not_connected
                }))
            }
            updateSpeed(0, 0)
        }
    }

    @SuppressLint("SetTextI18n")
    fun updateSpeed(txRate: Long, rxRate: Long) {
        if (!::txText.isInitialized || !::rxText.isInitialized) return
        txText.text = "▲  ${context.getString(R.string.speed, Formatter.formatFileSize(context, txRate))}"
        rxText.text = "▼  ${context.getString(R.string.speed, Formatter.formatFileSize(context, rxRate))}"
    }

    fun testConnection() {
        val activity = context as? MainActivity ?: return
        isEnabled = false
        setStatus(app.getText(R.string.connection_test_testing))
        runOnDefaultDispatcher {
            try {
                val elapsed = activity.urlTest()
                onMainDispatcher {
                    isEnabled = true
                    setStatus(app.getString(
                        if (DataStore.connectionTestURL.startsWith("https://"))
                            R.string.connection_test_available
                        else R.string.connection_test_available_http, elapsed
                    ))
                }
            } catch (e: Exception) {
                Logs.w(e.toString())
                onMainDispatcher {
                    isEnabled = true
                    setStatus(app.getString(R.string.connection_test_error, e.readableMessage))
                    activity.snackbar(app.getString(R.string.connection_test_error, e.readableMessage)).show()
                }
            }
        }
    }
}
