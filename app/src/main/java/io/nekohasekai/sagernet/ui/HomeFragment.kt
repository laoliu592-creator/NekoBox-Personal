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

class HomeFragment : ToolbarFragment(R.layout.layout_home) {

    private lateinit var status: TextView
    private lateinit var connectButton: MaterialCardView
    private lateinit var connectIcon: ImageView

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        status = view.findViewById(R.id.home_status)
        connectButton = view.findViewById(R.id.home_connect)
        connectIcon = connectButton.findViewById(R.id.home_connect_icon)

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
        val connected = state == BaseService.State.Connected
        val primaryColor = ContextCompat.getColor(requireContext(), R.color.shadowsocks_blue_500)
        val surfaceColor = ContextCompat.getColor(requireContext(), R.color.sora_surface)
        val iconColor = ContextCompat.getColor(
            requireContext(),
            if (connected) R.color.white else R.color.sora_text_secondary
        )
        connectButton.setCardBackgroundColor(if (connected) primaryColor else surfaceColor)
        connectButton.strokeColor = ContextCompat.getColor(
            requireContext(),
            if (connected) R.color.shadowsocks_blue_500 else R.color.sora_outline
        )
        connectIcon.setColorFilter(iconColor)
        connectButton.isEnabled =
            state != BaseService.State.Connecting && state != BaseService.State.Stopping
    }
}
