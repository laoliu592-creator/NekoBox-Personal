package io.nekohasekai.sagernet.ui

import android.os.Bundle
import android.view.View
import android.widget.TextView
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.bg.BaseService
import io.nekohasekai.sagernet.database.DataStore

class HomeFragment : ToolbarFragment(R.layout.layout_home) {

    private lateinit var status: TextView
    private lateinit var connectButton: View

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        status = view.findViewById(R.id.home_status)
        connectButton = view.findViewById(R.id.home_connect)

        connectButton.setOnClickListener {
            (requireActivity() as MainActivity).toggleService()
        }
        updateConnectionState()
    }

    override fun onResume() {
        super.onResume()
        if (::status.isInitialized) updateConnectionState()
    }

    fun refreshConnectionState() {
        if (view != null && ::status.isInitialized) updateConnectionState()
    }

    private fun updateConnectionState() {
        val state = DataStore.serviceState
        status.text = when (state) {
            BaseService.State.Connected -> "已连接"
            BaseService.State.Connecting -> "正在连接"
            BaseService.State.Stopping -> "正在断开"
            else -> "未连接"
        }
        connectButton.isEnabled =
            state != BaseService.State.Connecting && state != BaseService.State.Stopping
    }
}
