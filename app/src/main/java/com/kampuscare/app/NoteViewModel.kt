package com.kampuscare.app

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.map
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import com.kampuscare.app.data.*
import kotlinx.coroutines.launch

class NoteViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = NoteRepository(AppDatabase.get(app).noteDao())
    private val store = SettingsStore(app)

    private val _order = MutableLiveData(store.sortOrder)
    val order: LiveData<SortOrder> = _order
    val count: LiveData<Int> = repo.observeCount()
    // Belum ada nilai = memuat (progress); Empty = kosong; Success = berhasil
    val listState: LiveData<ListState> = _order.switchMap { repo.observeAll(it) }
        .map { if (it.isEmpty()) ListState.Empty else ListState.Success(it) }

    private val _form = MutableLiveData<FormState>(FormState.Idle)
    val form: LiveData<FormState> = _form
    private val _loaded = MutableLiveData<LoadState>()
    val loaded: LiveData<LoadState> = _loaded
    var formPopulated = false

    fun setOrder(o: SortOrder) { store.sortOrder = o; _order.value = o }
    fun observeNote(id: Long) = repo.observeById(id)

    fun loadNote(id: Long) {
        viewModelScope.launch {
            val n = repo.getById(id)
            _loaded.value = if (n == null) LoadState.NotFound else LoadState.Found(n)
        }
    }

    fun save(id: Long, judul: String, kategori: String?, lokasi: String, deskripsi: String) {
        if (_form.value is FormState.Saving) return // cegah ketukan ganda
        _form.value = FormState.Saving
        viewModelScope.launch {
            _form.value = when (val r = repo.save(id, judul, kategori, lokasi, deskripsi)) {
                is SaveResult.Success -> FormState.Success
                is SaveResult.Invalid -> FormState.Invalid(r.errors)
                SaveResult.NotFound -> FormState.NotFound
                is SaveResult.Failed -> FormState.Failed(r.message)
            }
        }
    }
    fun consumeForm() { _form.value = FormState.Idle }

    fun delete(id: Long, onDone: (Boolean) -> Unit) {
        viewModelScope.launch { onDone(repo.delete(id)) }
    }
}
