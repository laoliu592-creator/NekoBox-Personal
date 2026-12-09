package io.nekohasekai.sagernet.ui

import android.os.Bundle
import android.view.View
import android.widget.TextView
import io.nekohasekai.sagernet.R

class HomeFragment : ToolbarFragment(R.layout.layout_home) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        toolbar.setTitle("Sora")
        view.findViewById<TextView>(R.id.home_connect).setOnClickListener {
            (requireActivity() as MainActivity).binding.fab.performClick()
        }
        view.findViewById<TextView>(R.id.home_nodes).setOnClickListener {
            (requireActivity() as MainActivity).displayFragmentWithId(R.id.nav_configuration)
        }
        view.findViewById<TextView>(R.id.home_groups).setOnClickListener {
            (requireActivity() as MainActivity).displayFragmentWithId(R.id.nav_group)
        }
        view.findViewById<TextView>(R.id.home_routes).setOnClickListener {
            (requireActivity() as MainActivity).displayFragmentWithId(R.id.nav_route)
        }
    }
}
