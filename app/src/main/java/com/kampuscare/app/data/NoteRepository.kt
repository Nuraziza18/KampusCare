package com.kampuscare.app.data

import androidx.lifecycle.LiveData

sealed class SaveResult {
    data class Success(val id: Long) : SaveResult()
    data class Invalid(val errors: Map<Field, String>) : SaveResult()
    object NotFound : SaveResult()
    data class Failed(val message: String) : SaveResult()
}

/** Memusatkan validasi dan akses DAO. */
class NoteRepository(private val dao: NoteDao) {
    fun observeAll(order: SortOrder): LiveData<List<Note>> =
        if (order == SortOrder.NEWEST) dao.observeNewest() else dao.observeOldest()
    fun observeCount() = dao.observeCount()
    fun observeById(id: Long) = dao.observeById(id)
    suspend fun getById(id: Long) = dao.getById(id)
    suspend fun count() = dao.countNow()

    /** id == 0 -> catatan baru; id > 0 -> ubah record yang sama. */
    suspend fun save(id: Long, judul: String, kategori: String?, lokasi: String, deskripsi: String): SaveResult {
        val errors = NoteValidator.validate(judul, kategori, lokasi, deskripsi)
        if (errors.isNotEmpty()) return SaveResult.Invalid(errors)
        return try {
            if (id == 0L) {
                val note = Note(
                    judul = judul.trim(), kategori = kategori!!, lokasi = lokasi.trim(),
                    deskripsi = deskripsi.trim(), waktuDibuat = System.currentTimeMillis()
                )
                SaveResult.Success(dao.insert(note))
            } else {
                val old = dao.getById(id) ?: return SaveResult.NotFound
                dao.update(old.copy(
                    judul = judul.trim(), kategori = kategori!!,
                    lokasi = lokasi.trim(), deskripsi = deskripsi.trim()
                )) // id & waktuDibuat tetap dari record lama
                SaveResult.Success(id)
            }
        } catch (e: Exception) {
            SaveResult.Failed(e.message ?: "kesalahan tidak diketahui")
        }
    }

    suspend fun delete(id: Long): Boolean = dao.deleteById(id) > 0
}
