package com.kampuscare.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notes")
data class Note(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val judul: String,
    val kategori: String,
    val lokasi: String,
    val deskripsi: String,
    val waktuDibuat: Long
)
