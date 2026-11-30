package com.kampuscare.app.data

enum class Field { JUDUL, KATEGORI, LOKASI, DESKRIPSI }

/** Aturan validasi (Kotlin murni agar mudah diuji unit). */
object NoteValidator {
    const val JUDUL_MIN = 5
    const val JUDUL_MAX = 100
    const val LOKASI_MIN = 3
    const val LOKASI_MAX = 80
    const val DESK_MIN = 20
    const val DESK_MAX = 500
    val categories = listOf("Penerangan", "Kebersihan", "Perabot", "Jaringan", "Lainnya")

    fun validate(judul: String, kategori: String?, lokasi: String, deskripsi: String): Map<Field, String> {
        val e = linkedMapOf<Field, String>()
        if (judul.trim().length !in JUDUL_MIN..JUDUL_MAX)
            e[Field.JUDUL] = "Judul wajib diisi $JUDUL_MIN–$JUDUL_MAX karakter (spasi di tepi tidak dihitung)."
        if (kategori == null || kategori !in categories)
            e[Field.KATEGORI] = "Pilih salah satu kategori."
        if (lokasi.trim().length !in LOKASI_MIN..LOKASI_MAX)
            e[Field.LOKASI] = "Lokasi wajib diisi $LOKASI_MIN–$LOKASI_MAX karakter."
        if (deskripsi.trim().length !in DESK_MIN..DESK_MAX)
            e[Field.DESKRIPSI] = "Deskripsi wajib diisi $DESK_MIN–$DESK_MAX karakter."
        return e
    }
}
