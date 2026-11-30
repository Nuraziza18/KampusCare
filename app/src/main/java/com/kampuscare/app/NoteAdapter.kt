package com.kampuscare.app

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.kampuscare.app.data.Note
import com.kampuscare.app.databinding.ItemNoteBinding

class NoteAdapter(private val onClick: (Note) -> Unit) :
    ListAdapter<Note, NoteAdapter.VH>(Diff) {

    class VH(val b: ItemNoteBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemNoteBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(h: VH, position: Int) {
        val n = getItem(position)
        h.b.tvJudul.text = n.judul
        h.b.tvKategori.text = n.kategori
        h.b.tvLokasi.text = h.b.root.context.getString(R.string.fmt_lokasi, n.lokasi)
        h.b.tvWaktu.text = Fmt.time(n.waktuDibuat)
        h.b.root.setOnClickListener { onClick(n) }
    }

    private object Diff : DiffUtil.ItemCallback<Note>() {
        override fun areItemsTheSame(a: Note, b: Note) = a.id == b.id
        override fun areContentsTheSame(a: Note, b: Note) = a == b
    }
}
