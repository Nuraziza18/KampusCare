package com.kampuscare.app.data

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface NoteDao {
    @Insert suspend fun insert(note: Note): Long
    @Update suspend fun update(note: Note): Int
    @Query("DELETE FROM notes WHERE id = :id") suspend fun deleteById(id: Long): Int
    @Query("SELECT * FROM notes WHERE id = :id") suspend fun getById(id: Long): Note?
    @Query("SELECT COUNT(*) FROM notes") suspend fun countNow(): Int

    @Query("SELECT * FROM notes ORDER BY waktuDibuat DESC, id DESC")
    fun observeNewest(): LiveData<List<Note>>
    @Query("SELECT * FROM notes ORDER BY waktuDibuat ASC, id ASC")
    fun observeOldest(): LiveData<List<Note>>
    @Query("SELECT * FROM notes WHERE id = :id")
    fun observeById(id: Long): LiveData<Note?>
    @Query("SELECT COUNT(*) FROM notes")
    fun observeCount(): LiveData<Int>
}
