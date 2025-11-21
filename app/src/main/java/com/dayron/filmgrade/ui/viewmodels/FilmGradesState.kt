package com.dayron.filmgrade.ui.viewmodels

data class FilmGradesState (
    val filmName: String = "",
    val gradeInput: String = "15",
    val roundUp: Boolean = false,
    val totalGrade: String = "",
    val id: Int? = 0,
)