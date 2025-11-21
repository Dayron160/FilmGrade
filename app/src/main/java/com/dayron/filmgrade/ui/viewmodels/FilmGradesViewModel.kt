package com.dayron.filmgrade.ui.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.dayron.filmgrade.data.Film
import com.dayron.filmgrade.data.FilmGradesDatabase
import com.dayron.filmgrade.data.FilmGradesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.NumberFormat
import kotlin.math.ceil

class FilmGradesViewModel(application: Application) : AndroidViewModel(application) {
    private val _uiState = MutableStateFlow(FilmGradesState())
    val uiState: StateFlow<FilmGradesState> = _uiState.asStateFlow()

    private var currentFilmId: Int = 0

    fun updateFilmName(newFilmName: String) {
        _uiState.update { currentState ->
            currentState.copy(filmName = newFilmName)
        }
        calculateGrade() // Recalculate the grade each time the amount changes
    }

    fun updateGradeInput(newGradeInput: String) {
        _uiState.update { currentState ->
            currentState.copy(gradeInput = newGradeInput)
        }
        calculateGrade() // Recalculate the grade each time the amount changes
    }

    fun updateRoundUp(shouldRoundUp: Boolean) {
        _uiState.update { currentState ->
            currentState.copy(roundUp = shouldRoundUp)
        }
        calculateGrade() // Recalculate the grade each time the amount changes
    }

    private fun calculateGrade() {
        val grade  = _uiState.value.gradeInput.toDoubleOrNull() ?: 0.0
        val roundUp  = _uiState.value.roundUp

        var finalGrade = grade / 100
        if (roundUp) {
            finalGrade = ceil(finalGrade)
        }
        val formattedGrade = NumberFormat.getCurrencyInstance().format(finalGrade)
        _uiState.update { currentState ->
            currentState.copy(totalGrade = formattedGrade)
        }
    }

    private val filmGradesRepository: FilmGradesRepository = FilmGradesRepository(
        FilmGradesDatabase.getDatabase(application).filmDao()
    )

    fun saveGradeCalculation() {
        // Launch a coroutine in the ViewModel's scope
        viewModelScope.launch {
            val film = Film(
                id = currentFilmId, // Use currentFilmId if it exists, otherwise 0 for a new entry
                filmName = _uiState.value.filmName,
                grade = _uiState.value.gradeInput.toDoubleOrNull() ?: 15.0,
                roundUp = _uiState.value.roundUp
            )
            // Use the repository to insert the tip
            if (currentFilmId == 0) {
                filmGradesRepository.insertFilm(film)
            } else {
                filmGradesRepository.updateFilm(film)
            }
        }
    }

    fun loadFilmById(filmId: Int) {
        currentFilmId = filmId
        viewModelScope.launch {
            // Fetch the film from the repository
            val film = filmGradesRepository.getFilmById(filmId).firstOrNull()
            film?.let {
                // Update the UI state with the fetched tip data
                _uiState.update { currentState ->
                    currentState.copy(
                        id = it.id,
                        filmName = it.filmName,
                        gradeInput = it.grade.toString(),
                        roundUp = it.roundUp
                    )
                }
                // Recalculate grade and total for the loaded values
                calculateGrade()
            }
        }
    }

    fun resetFilm() {
        currentFilmId = 0
        _uiState.value = FilmGradesState() // Reset to default state
    }

    fun deleteFilm() {
        val filmId = currentFilmId ?: return // If no current film, do nothing
        val film = Film(
            id = filmId,
            filmName = _uiState.value.filmName,
            grade = _uiState.value.gradeInput.toDoubleOrNull() ?: 15.0,
            roundUp = _uiState.value.roundUp
        )
        viewModelScope.launch {
            filmGradesRepository.deleteFilm(film)
        }
    }
}