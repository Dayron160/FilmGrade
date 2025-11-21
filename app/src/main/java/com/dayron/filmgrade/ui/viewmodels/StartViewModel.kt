package com.dayron.filmgrade.ui.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.dayron.filmgrade.data.Film
import com.dayron.filmgrade.data.FilmGradesDatabase
import com.dayron.filmgrade.data.FilmGradesRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/**
 * ViewModel for the Start screen.
 */
class StartViewModel(application: Application) : AndroidViewModel(application) {

    private val tipRepository: FilmGradesRepository = FilmGradesRepository(
        FilmGradesDatabase.getDatabase(application).filmDao()
    )

    val uiState: StateFlow<StartUiState> = tipRepository.getAllFilms()
        .map { StartUiState(it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
            initialValue = StartUiState()
        )

    companion object {
        // Timeout for keeping the flow active while there are no subscribers.
        private const val TIMEOUT_MILLIS = 5_000L
    }
}

/**
 * The UI state for the Start screen.
 */
data class StartUiState(
    val itemList :List<Film> = listOf()
)