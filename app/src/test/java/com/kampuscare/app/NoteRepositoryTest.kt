package com.kampuscare.app

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.kampuscare.app.data.*
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class NoteRepositoryTest {
    private lateinit var db: AppDatabase
    private lateinit var repo: NoteRepository
    private val desk = "Lampu ruang kuliah padam sejak pagi tadi hari ini."

    @Before fun setUp() {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), AppDatabase::class.java)
            .allowMainThreadQueries().build()
        repo = NoteRepository(db.noteDao())
    }
    @After fun tearDown() = db.close()

    private suspend fun add(i: Int) = repo.save(0, "Lampu mati $i", "Penerangan", "Gedung A R.$i", desk)

    @Test fun U02_tidak_valid_tidak_menambah() = runBlocking {
        assertTrue(repo.save(0, "", null, "", "") is SaveResult.Invalid)
        assertEquals(0, repo.count())
    }
    @Test fun U03_valid_memperoleh_id() = runBlocking {
        val r = add(1) as SaveResult.Success
        assertTrue(r.id > 0); assertEquals(1, repo.count())
    }
    @Test fun U04_lima_catatan() = runBlocking {
        repeat(5) { add(it + 1) }; assertEquals(5, repo.count())
    }
    @Test fun U06_ubah_id_dan_waktu_tetap() = runBlocking {
        val id = (add(1) as SaveResult.Success).id
        val before = repo.getById(id)!!
        repo.save(id, "Judul sudah diubah", "Jaringan", "Perpustakaan", desk)
        val after = repo.getById(id)!!
        assertEquals(before.id, after.id); assertEquals(before.waktuDibuat, after.waktuDibuat)
        assertEquals("Judul sudah diubah", after.judul); assertEquals(1, repo.count())
    }
    @Test fun U08_hapus() = runBlocking {
        val id = (add(1) as SaveResult.Success).id
        assertTrue(repo.delete(id)); assertNull(repo.getById(id)); assertEquals(0, repo.count())
    }
    @Test fun U15_id_tidak_ditemukan_tanpa_record_pengganti() = runBlocking {
        assertTrue(repo.save(999, "Judul valid", "Perabot", "Gedung B", desk) is SaveResult.NotFound)
        assertEquals(0, repo.count())
    }
}
