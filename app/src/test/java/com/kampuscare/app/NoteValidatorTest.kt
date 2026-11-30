package com.kampuscare.app

import com.kampuscare.app.data.Field
import com.kampuscare.app.data.NoteValidator
import org.junit.Assert.*
import org.junit.Test

class NoteValidatorTest {
    private val desk = "Lampu ruang kuliah padam sejak pagi tadi."
    @Test fun kosong_ditolak() = assertEquals(4, NoteValidator.validate("", null, "", "").size)
    @Test fun valid_diterima() = assertTrue(NoteValidator.validate("Lampu mati", "Penerangan", "Gedung A", desk).isEmpty())
    @Test fun judul_4_ditolak_5_diterima() {
        assertTrue(NoteValidator.validate("abcd", "Perabot", "Gedung A", desk).containsKey(Field.JUDUL))
        assertFalse(NoteValidator.validate("abcde", "Perabot", "Gedung A", desk).containsKey(Field.JUDUL))
    }
    @Test fun spasi_tepi_dihapus() =
        assertTrue(NoteValidator.validate("  abcd  ", "Perabot", "Gedung A", desk).containsKey(Field.JUDUL))
    @Test fun judul_101_ditolak() =
        assertTrue(NoteValidator.validate("a".repeat(101), "Perabot", "Gedung A", desk).containsKey(Field.JUDUL))
    @Test fun petunjuk_bukan_kategori() =
        assertTrue(NoteValidator.validate("Lampu mati", "Pilih kategori", "Gedung A", desk).containsKey(Field.KATEGORI))
    @Test fun deskripsi_19_ditolak_20_diterima() {
        assertTrue(NoteValidator.validate("Lampu mati", "Jaringan", "Gedung A", "a".repeat(19)).containsKey(Field.DESKRIPSI))
        assertFalse(NoteValidator.validate("Lampu mati", "Jaringan", "Gedung A", "a".repeat(20)).containsKey(Field.DESKRIPSI))
    }
}
