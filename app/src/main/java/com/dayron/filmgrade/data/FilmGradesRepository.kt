package com.dayron.filmgrade.data

import kotlinx.coroutines.flow.Flow

class FilmGradesRepository(private val filmDao: FilmDao) {
    fun getAllFilms(): Flow<List<Film>> = filmDao.getAllFilms()

    fun getFilmById(id: Int): Flow<Film?> = filmDao.getFilmById(id)

    suspend fun insertFilm(film: Film) = filmDao.insertFilm(film)

    suspend fun updateFilm(film: Film) = filmDao.updateFilm(film)

    suspend fun deleteFilm(film: Film) = filmDao.deleteFilm(film)
}