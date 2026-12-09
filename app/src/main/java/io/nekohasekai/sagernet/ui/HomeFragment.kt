package io.nekohasekai.sagernet.ui

import android.os.Bundle
import android.view.View
import android.widget.TextView
import com.google.android.material.button.MaterialButton
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.database.DataStore

class HomeFragment : ToolbarFragment(R.layout.layout_home) {

    private lateinit var status: TextView
    private lateinit var connectButton: MaterialButton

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
        val connected = state.connected
        status.text = if (connected) "已连接" else if (state.started) "正在连接" else "未连接"
        connectButton.text = if (state.canStop) "断开" else "连接"
    }
}
