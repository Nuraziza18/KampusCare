package com.kampuscare.app

import android.content.pm.ApplicationInfo
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.kampuscare.app.data.SortOrder
import com.kampuscare.app.databinding.FragmentSettingsBinding

class SettingsFragment : Fragment() {
    private var _b: FragmentSettingsBinding? = null
    private val b get() = _b!!
    private val vm: NoteViewModel by activityViewModels()

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View {
        _b = FragmentSettingsBinding.inflate(i, c, false); return b.root
    }
    override fun onViewCreated(view: View, s: Bundle?) {
        b.rbNewest.isChecked = vm.order.value != SortOrder.OLDEST
        b.rbOldest.isChecked = vm.order.value == SortOrder.OLDEST
        b.rgSort.setOnCheckedChangeListener { _, id ->
            vm.setOrder(if (id == R.id.rbOldest) SortOrder.OLDEST else SortOrder.NEWEST)
        }
        // Skenario uji terkontrol U15 (hanya build debug)
        val debuggable = (requireContext().applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
        b.btnDebugMissing.isVisible = debuggable
        b.btnDebugMissing.setOnClickListener { (requireActivity() as MainActivity).openDetail(9_999_999L) }
    }
    override fun onResume() { super.onResume(); requireActivity().title = getString(R.string.nav_settings) }
    override fun onDestroyView() { super.onDestroyView(); _b = null }
}
