package com.kampuscare.app

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.kampuscare.app.databinding.FragmentDetailBinding

class DetailFragment : Fragment() {
    private var _b: FragmentDetailBinding? = null
    private val b get() = _b!!
    private val vm: NoteViewModel by activityViewModels()
    private var noteId = 0L
    private var deleting = false
    private var dialog: Dialog? = null

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View {
        _b = FragmentDetailBinding.inflate(i, c, false); return b.root
    }

    override fun onViewCreated(view: View, s: Bundle?) {
        noteId = requireArguments().getLong(ARG_ID)
        vm.observeNote(noteId).observe(viewLifecycleOwner) { n ->
            if (n == null) { // tidak ditemukan / sudah dihapus -> pesan + kembali dengan aman
                val msg = if (deleting) R.string.msg_deleted else R.string.msg_not_found
                Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
                parentFragmentManager.popBackStack()
            } else {
                b.tvJudul.text = n.judul
                b.tvKategori.text = n.kategori
                b.tvLokasi.text = getString(R.string.fmt_lokasi, n.lokasi)
                b.tvWaktu.text = getString(R.string.fmt_waktu, Fmt.time(n.waktuDibuat))
                b.tvDeskripsi.text = n.deskripsi
            }
        }
        b.btnEdit.setOnClickListener { startActivity(FormActivity.intent(requireContext(), noteId)) }
        b.btnDelete.setOnClickListener {
            dialog = MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.dialog_delete_title)
                .setMessage(R.string.dialog_delete_msg)
                .setNegativeButton(R.string.cancel, null) // Batal -> data tetap
                .setPositiveButton(R.string.delete) { _, _ ->
                    deleting = true
                    vm.delete(noteId) { ok ->
                        if (!ok) { deleting = false
                            if (isAdded) Toast.makeText(requireContext(), R.string.msg_not_found, Toast.LENGTH_SHORT).show() }
                    }
                }.show()
        }
    }
    override fun onResume() { super.onResume(); requireActivity().title = getString(R.string.title_detail) }
    override fun onDestroyView() { super.onDestroyView(); dialog?.dismiss(); dialog = null; _b = null }

    companion object {
        private const val ARG_ID = "arg_id"
        fun newInstance(id: Long) = DetailFragment().apply { arguments = Bundle().apply { putLong(ARG_ID, id) } }
    }
}
