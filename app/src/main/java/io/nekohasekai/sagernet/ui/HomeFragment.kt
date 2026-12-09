package io.nekohasekai.sagernet.ui

import android.os.Bundle
import android.view.View
import android.widget.TextView
import com.google.android.material.button.MaterialButton
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.database.DataStore

class HomeFragment : ToolbarFragment(R.layout.layout_home) {

    private lateinit var status: TextView
    private lateinit var statusDetail: TextView
    private lateinit var connectButton: MaterialButton

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        toolbar.title = getString(R.string.app_name)

        status = view.findViewById(R.id.home_status)
        statusDetail = view.findViewById(R.id.home_status_detail)
        connectButton = view.findViewById(R.id.home_connect)

        connectButton.setOnClickListener {
            (requireActivity() as MainActivity).binding.fab.performClick()
        }
        view.findViewById<View>(R.id.home_search).setOnClickListener {
            val activity = requireActivity() as MainActivity
            activity.displayFragmentWithId(R.id.nav_configuration)
            activity.supportFragmentManager.executePendingTransactions()
            (activity.supportFragmentManager.findFragmentById(R.id.fragment_holder) as? ConfigurationFragment)
                ?.focusSearch()
        }
        view.findViewById<View>(R.id.home_open_nodes).setOnClickListener {
            (requireActivity() as MainActivity).displayFragmentWithId(R.id.nav_configuration)
        }
        view.findViewById<View>(R.id.home_open_groups).setOnClickListener {
            (requireActivity() as MainActivity).displayFragmentWithId(R.id.nav_group)
        }
        view.findViewById<View>(R.id.home_open_routes).setOnClickListener {
            (requireActivity() as MainActivity).displayFragmentWithId(R.id.nav_route)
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
        statusDetail.text = if (connected) "流量正在通过所选节点转发" else "连接后流量将通过所选节点转发"
        connectButton.text = if (state.canStop) "断开连接" else "连接 VPN"
    }
}
