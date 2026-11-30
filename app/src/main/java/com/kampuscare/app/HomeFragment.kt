package com.kampuscare.app

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.kampuscare.app.databinding.FragmentHomeBinding

class HomeFragment : Fragment() {
    private var _b: FragmentHomeBinding? = null
    private val b get() = _b!!
    private val vm: NoteViewModel by activityViewModels()

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View {
        _b = FragmentHomeBinding.inflate(i, c, false); return b.root
    }
    override fun onViewCreated(view: View, s: Bundle?) {
        vm.count.observe(viewLifecycleOwner) { b.tvCount.text = it.toString() }
        b.btnAdd.setOnClickListener { startActivity(FormActivity.intent(requireContext())) }
    }
    override fun onResume() { super.onResume(); requireActivity().title = getString(R.string.nav_home) }
    override fun onDestroyView() { super.onDestroyView(); _b = null }
}
