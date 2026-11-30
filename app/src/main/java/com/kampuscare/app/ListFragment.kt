package com.kampuscare.app

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.kampuscare.app.databinding.FragmentListBinding

class ListFragment : Fragment() {
    private var _b: FragmentListBinding? = null
    private val b get() = _b!!
    private val vm: NoteViewModel by activityViewModels()

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View {
        _b = FragmentListBinding.inflate(i, c, false); return b.root
    }
    override fun onViewCreated(view: View, s: Bundle?) {
        val adapter = NoteAdapter { (requireActivity() as MainActivity).openDetail(it.id) }
        b.rvNotes.layoutManager = LinearLayoutManager(requireContext())
        b.rvNotes.adapter = adapter
        val add = View.OnClickListener { startActivity(FormActivity.intent(requireContext())) }
        b.fabAdd.setOnClickListener(add)
        b.btnFirst.setOnClickListener(add)

        vm.listState.observe(viewLifecycleOwner) { st ->
            b.progress.isVisible = false
            b.emptyState.isVisible = st is ListState.Empty
            b.rvNotes.isVisible = st is ListState.Success
            if (st is ListState.Success) adapter.submitList(st.notes)
        }
    }
    override fun onResume() { super.onResume(); requireActivity().title = getString(R.string.nav_list) }
    override fun onDestroyView() { super.onDestroyView(); b.rvNotes.adapter = null; _b = null }
}
