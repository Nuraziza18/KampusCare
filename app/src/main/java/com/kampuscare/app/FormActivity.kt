package com.kampuscare.app

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import com.kampuscare.app.data.Field
import com.kampuscare.app.data.NoteValidator
import com.kampuscare.app.databinding.ActivityFormBinding

class FormActivity : AppCompatActivity() {
    private lateinit var b: ActivityFormBinding
    private val vm: NoteViewModel by viewModels()
    private var noteId = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "FormActivity onCreate (savedState=${savedInstanceState != null})")
        b = ActivityFormBinding.inflate(layoutInflater)
        setContentView(b.root)
        setSupportActionBar(b.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        noteId = intent.getLongExtra(EXTRA_ID, 0L)
        title = getString(if (noteId == 0L) R.string.title_add else R.string.title_edit)

        val items = listOf(getString(R.string.hint_kategori)) + NoteValidator.categories
        b.spKategori.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, items).also {
            it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }

        if (noteId != 0L) {
            if (vm.loaded.value == null) vm.loadNote(noteId)
            vm.loaded.observe(this) { s ->
                when (s) {
                    is LoadState.NotFound -> { toast(getString(R.string.msg_not_found)); finish() }
                    is LoadState.Found -> if (!vm.formPopulated) { // jangan menimpa input saat rotasi
                        vm.formPopulated = true
                        b.etJudul.setText(s.note.judul)
                        b.etLokasi.setText(s.note.lokasi)
                        b.etDeskripsi.setText(s.note.deskripsi)
                        b.spKategori.setSelection(NoteValidator.categories.indexOf(s.note.kategori) + 1)
                    }
                }
            }
        }

        b.btnSimpan.setOnClickListener {
            clearErrors()
            val pos = b.spKategori.selectedItemPosition
            vm.save(
                noteId, b.etJudul.text.toString(),
                if (pos == 0) null else NoteValidator.categories[pos - 1],
                b.etLokasi.text.toString(), b.etDeskripsi.text.toString()
            )
        }

        vm.form.observe(this) { render(it) }
    }

    private fun render(s: FormState) {
        b.progress.isVisible = s is FormState.Saving
        b.btnSimpan.isEnabled = s !is FormState.Saving
        when (s) {
            is FormState.Invalid -> {
                b.tilJudul.error = s.errors[Field.JUDUL]
                b.tilLokasi.error = s.errors[Field.LOKASI]
                b.tilDeskripsi.error = s.errors[Field.DESKRIPSI]
                b.tvKategoriError.text = s.errors[Field.KATEGORI]
                b.tvKategoriError.isVisible = s.errors.containsKey(Field.KATEGORI)
                vm.consumeForm()
            }
            is FormState.Success -> {
                toast(getString(R.string.msg_saved)); vm.consumeForm()
                setResult(RESULT_OK); finish()
            }
            is FormState.Failed -> { toast(getString(R.string.msg_failed, s.message)); vm.consumeForm() }
            is FormState.NotFound -> { toast(getString(R.string.msg_not_found)); vm.consumeForm(); finish() }
            else -> Unit
        }
    }

    private fun clearErrors() {
        b.tilJudul.error = null; b.tilLokasi.error = null
        b.tilDeskripsi.error = null; b.tvKategoriError.isVisible = false
    }

    private fun toast(m: String) = Toast.makeText(this, m, Toast.LENGTH_SHORT).show()
    override fun onSupportNavigateUp(): Boolean { finish(); return true }

    override fun onStart() { super.onStart(); Log.d(TAG, "FormActivity onStart") }
    override fun onResume() { super.onResume(); Log.d(TAG, "FormActivity onResume") }
    override fun onPause() { super.onPause(); Log.d(TAG, "FormActivity onPause") }
    override fun onStop() { super.onStop(); Log.d(TAG, "FormActivity onStop") }
    override fun onDestroy() { super.onDestroy(); Log.d(TAG, "FormActivity onDestroy (changing=$isChangingConfigurations)") }

    companion object {
        const val EXTRA_ID = "extra_note_id"
        private const val TAG = "KampusCare"
        fun intent(c: Context, id: Long = 0L) =
            Intent(c, FormActivity::class.java).putExtra(EXTRA_ID, id)
    }
}
