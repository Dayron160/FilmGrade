package com.dayron.filmgrade.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "films")
data class Film (
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val filmName: String,
    val grade: Double,
    val roundUp: Boolean,
)