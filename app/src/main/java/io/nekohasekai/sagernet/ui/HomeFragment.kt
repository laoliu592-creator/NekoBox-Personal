package io.nekohasekai.sagernet.ui

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.google.android.material.card.MaterialCardView
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.bg.BaseService
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.database.SagerDatabase

class HomeFragment : ToolbarFragment(R.layout.layout_home) {

    private lateinit var status: TextView
    private lateinit var connectButton: MaterialCardView
    private lateinit var connectIcon: ImageView
    private lateinit var connectGlow: View
    private lateinit var nodeName: TextView
    private lateinit var nodeType: TextView
    private lateinit var nodePing: TextView

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        status = view.findViewById(R.id.home_status)
        connectButton = view.findViewById(R.id.home_connect)
        connectIcon = connectButton.findViewById(R.id.home_connect_icon)
        connectGlow = view.findViewById(R.id.home_connect_glow)
        nodeName = view.findViewById(R.id.home_node_name)
        nodeType = view.findViewById(R.id.home_node_type)
        nodePing = view.findViewById(R.id.home_node_ping)

        connectButton.setOnClickListener {
            (requireActivity() as MainActivity).toggleService()
        }
        view.findViewById<MaterialCardView>(R.id.home_selected_node).setOnClickListener {
            (requireActivity() as MainActivity).displayFragmentWithId(R.id.nav_configuration)
        }
        updateConnectionState()
        updateSelectedNode()
    }

    override fun onResume() {
        super.onResume()
        if (::status.isInitialized) {
            updateConnectionState()
            updateSelectedNode()
        }
    }

    fun refreshConnectionState() {
        if (view != null && ::status.isInitialized) updateConnectionState()
    }

    private fun updateSelectedNode() {
        val profile = runCatching {
            if (DataStore.selectedProxy > 0L) {
                SagerDatabase.proxyDao.getById(DataStore.selectedProxy)
            } else null
        }.getOrNull()

        if (profile == null) {
            nodeName.text = "未选择节点"
            nodeType.text = "请选择一个节点"
            nodePing.text = "— ms"
            return
        }

        nodeName.text = profile.displayName()
        nodeType.text = profile.displayType()
        nodePing.text = if (profile.ping > 0) "${profile.ping} ms" else "— ms"
    }

    private fun updateConnectionState() {
        val state = DataStore.serviceState
        status.text = when (state) {
            BaseService.State.Connected -> "已连接"
            BaseService.State.Connecting -> "正在连接"
            BaseService.State.Stopping -> "正在断开"
            else -> "未连接"
        }
        val connected = state == BaseService.State.Connected
        val primaryColor = ContextCompat.getColor(requireContext(), R.color.sora_mint_500)
        val surfaceColor = ContextCompat.getColor(requireContext(), R.color.sora_surface)
        val iconColor = ContextCompat.getColor(
            requireContext(),
            if (connected) R.color.sora_mint_500 else R.color.sora_text_secondary
        )
        connectGlow.visibility = if (connected) View.VISIBLE else View.INVISIBLE
        connectButton.cardElevation = if (connected) 10f * resources.displayMetrics.density else 4f * resources.displayMetrics.density
        connectButton.strokeWidth = if (connected) {
            (2f * resources.displayMetrics.density).toInt()
        } else {
            (1f * resources.displayMetrics.density).toInt()
        }
        connectButton.setCardBackgroundColor(surfaceColor)
        connectButton.strokeColor = if (connected) primaryColor else ContextCompat.getColor(
            requireContext(), R.color.sora_outline
        )
        connectIcon.setColorFilter(iconColor)
        status.setTextColor(if (connected) primaryColor else ContextCompat.getColor(
            requireContext(), R.color.sora_text_secondary
        ))
        connectButton.isEnabled =
            state != BaseService.State.Connecting && state != BaseService.State.Stopping
    }
}
