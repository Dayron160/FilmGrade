package com.dayron.filmgrade.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface FilmDao {
    @Query("SELECT * FROM films ORDER BY id ASC")
    fun getAllFilms(): Flow<List<Film>>

    @Query("SELECT * FROM films WHERE id = :id")
    fun getFilmById(id: Int): Flow<Film?>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertFilm(film: Film)

    @Update
    suspend fun updateFilm(film: Film)

    @Delete
    suspend fun deleteFilm(film: Film)
}